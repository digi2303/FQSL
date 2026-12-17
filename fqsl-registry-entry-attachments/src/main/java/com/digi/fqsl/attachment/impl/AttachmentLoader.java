/*
 * Copyright 2021 The Quilt Project
 * Copyright 2026 digi
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.digi.fqsl.attachment.impl;

import java.io.Reader;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;

import com.digi.fqsl.attachment.api.RegistryEntryAttachment;
import com.digi.fqsl.base.impl.Fqsl;

@ApiStatus.Internal
public final class AttachmentLoader extends SimpleReloadListener<List<AttachmentLoader.Loaded<?, ?>>> {
	public static final Identifier ID = Fqsl.id("registry_entry_attachments");
	private static final Logger LOGGER = Fqsl.logger("Registry Entry Attachments");

	private final PackType packType;
	private final Set<RegistryEntryAttachment.Side> sides;

	public AttachmentLoader(PackType packType) {
		this.packType = packType;
		this.sides = packType == PackType.SERVER_DATA
				? Set.of(RegistryEntryAttachment.Side.COMMON, RegistryEntryAttachment.Side.SERVER)
				: Set.of(RegistryEntryAttachment.Side.CLIENT);
	}

	@Override
	protected List<Loaded<?, ?>> prepare(PreparableReloadListener.SharedState state) {
		DynamicOps<JsonElement> ops = this.packType == PackType.SERVER_DATA
				? RegistryOps.create(JsonOps.INSTANCE, state.get(ResourceLoader.REGISTRY_LOOKUP_KEY))
				: JsonOps.INSTANCE;

		return AttachmentRegistry.all()
				.filter(attachment -> this.sides.contains(attachment.side()))
				.<Loaded<?, ?>>map(attachment -> load(attachment, state.resourceManager(), ops))
				.toList();
	}

	@Override
	protected void apply(List<Loaded<?, ?>> prepared, PreparableReloadListener.SharedState state) {
		prepared.forEach(Loaded::apply);

		if (this.packType == PackType.CLIENT_RESOURCES && AttachmentRegistry.tagsLoaded()) {
			prepared.forEach(loaded -> loaded.attachment().warnAboutFilteredValues());
		}
	}

	public static Identifier file(RegistryEntryAttachment<?, ?> attachment) {
		Identifier registryId = attachment.registry().key().identifier();
		return attachment.id().withPath(path -> "attachments/" + registryId.getNamespace() + "/" + registryId.getPath() + "/" + path + ".json");
	}

	private static <R, V> Loaded<R, V> load(RegistryEntryAttachmentImpl<R, V> attachment, ResourceManager resourceManager, DynamicOps<JsonElement> ops) {
		AttachmentValues<R, V> values = new AttachmentValues<>();
		Identifier file = file(attachment);

		for (Resource resource : resourceManager.getResourceStack(file)) {
			try (Reader reader = resource.openAsReader()) {
				readFile(attachment, JsonParser.parseReader(reader), values, ops, new Source(file, resource.sourcePackId()));
			} catch (Exception exception) {
				LOGGER.error("Couldn't read attachment file {} from pack {}", file, resource.sourcePackId(), exception);
			}
		}

		return new Loaded<>(attachment, values);
	}

	private static <R, V> void readFile(RegistryEntryAttachmentImpl<R, V> attachment, JsonElement json, AttachmentValues<R, V> values, DynamicOps<JsonElement> ops, Source source) {
		JsonObject root = GsonHelper.convertToJsonObject(json, "attachment file");

		if (GsonHelper.getAsBoolean(root, "replace", false)) {
			values.clear();
		}

		JsonElement entries = root.get("values");

		if (entries == null) {
			throw new IllegalArgumentException("Missing \"values\"");
		}

		if (entries.isJsonObject()) {
			for (Map.Entry<String, JsonElement> entry : entries.getAsJsonObject().entrySet()) {
				readValue(attachment, entry.getKey(), entry.getValue(), true, values, ops, source);
			}
		} else if (entries.isJsonArray()) {
			for (JsonElement element : entries.getAsJsonArray()) {
				JsonObject entry = GsonHelper.convertToJsonObject(element, "value entry");
				JsonElement value = entry.get("value");

				if (value == null) {
					throw new IllegalArgumentException("Missing \"value\" in " + entry);
				}

				readValue(attachment, GsonHelper.getAsString(entry, "id"), value, GsonHelper.getAsBoolean(entry, "required", true), values, ops, source);
			}
		} else {
			throw new IllegalArgumentException("\"values\" must be an object or an array");
		}
	}

	private static <R, V> void readValue(RegistryEntryAttachmentImpl<R, V> attachment, String key, JsonElement json, boolean required, AttachmentValues<R, V> values, DynamicOps<JsonElement> ops, Source source) {
		V value = attachment.codec().parse(ops, json).resultOrPartial(error -> LOGGER.error("Invalid value for {} in {}: {}", key, source, error)).orElse(null);

		if (value == null) {
			return;
		}

		if (key.startsWith("#")) {
			values.put(TagKey.create(attachment.registry().key(), Identifier.parse(key.substring(1))), value);
			return;
		}

		Identifier id = Identifier.parse(key);

		attachment.registry().getOptional(id).ifPresentOrElse(entry -> {
			if (attachment.accepts(entry)) {
				values.put(entry, value);
			} else {
				LOGGER.warn("Ignoring the value for {} in {}: the validator of {} rejects it", id, source, attachment);
			}
		}, () -> {
			if (required) {
				LOGGER.warn("Unknown entry {} in {}. Mark it \"required\": false if it comes from an optional mod.", id, source);
			}
		});
	}

	private record Source(Identifier file, String pack) {
		@Override
		public String toString() {
			return this.file + " from pack " + this.pack;
		}
	}

	record Loaded<R, V>(RegistryEntryAttachmentImpl<R, V> attachment, AttachmentValues<R, V> values) {
		void apply() {
			this.attachment.setDataValues(this.values);
		}
	}
}
