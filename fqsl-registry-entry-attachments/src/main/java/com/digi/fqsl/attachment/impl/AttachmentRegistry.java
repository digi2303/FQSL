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

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import com.digi.fqsl.attachment.api.RegistryEntryAttachment;

@ApiStatus.Internal
public final class AttachmentRegistry {
	private static final Map<Identifier, Map<Identifier, RegistryEntryAttachmentImpl<?, ?>>> ATTACHMENTS = new ConcurrentHashMap<>();
	private static volatile boolean tagsLoaded;

	private AttachmentRegistry() {
	}

	public static void register(RegistryEntryAttachmentImpl<?, ?> attachment) {
		Identifier registryId = attachment.registry().key().identifier();

		if (BuiltInRegistries.REGISTRY.getValue(registryId) != attachment.registry()) {
			throw new IllegalArgumentException("Can't attach values to " + registryId + ": attachments only work on static registries in BuiltInRegistries");
		}

		RegistryEntryAttachmentImpl<?, ?> existing = ATTACHMENTS.computeIfAbsent(registryId, id -> new ConcurrentHashMap<>()).putIfAbsent(attachment.id(), attachment);

		if (existing != null) {
			throw new IllegalStateException("An attachment " + attachment.id() + " already exists for registry " + registryId);
		}
	}

	@SuppressWarnings("unchecked")
	public static <R, V> Optional<RegistryEntryAttachment<R, V>> get(Registry<R> registry, Identifier id) {
		return find(registry.key().identifier(), id).map(attachment -> (RegistryEntryAttachment<R, V>) attachment);
	}

	public static Optional<RegistryEntryAttachmentImpl<?, ?>> find(Identifier registryId, Identifier id) {
		return Optional.ofNullable(ATTACHMENTS.getOrDefault(registryId, Map.of()).get(id));
	}

	public static Stream<RegistryEntryAttachmentImpl<?, ?>> all() {
		return ATTACHMENTS.values().stream().flatMap(attachments -> attachments.values().stream());
	}

	public static boolean tagsLoaded() {
		return tagsLoaded;
	}

	public static void onTagsLoaded() {
		tagsLoaded = true;
		all().forEach(attachment -> {
			attachment.clearCache();
			attachment.warnAboutFilteredValues();
		});
	}
}
