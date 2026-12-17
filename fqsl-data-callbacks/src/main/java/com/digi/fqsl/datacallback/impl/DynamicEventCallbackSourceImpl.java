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
package com.digi.fqsl.datacallback.impl;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.packs.resources.Resource;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;

import com.digi.fqsl.datacallback.api.CodecAware;
import com.digi.fqsl.datacallback.api.CodecMap;

@ApiStatus.Internal
public final class DynamicEventCallbackSourceImpl<T extends CodecAware> extends SimpleReloadListener<Map<Identifier, DynamicEventCallbackSourceImpl.Entry<T>>> {
	private static final Logger LOGGER = LogUtils.getLogger();

	private final Identifier id;
	private final FileToIdConverter files;
	private final Codec<Entry<T>> codec;
	private final Event<T> event;
	private final Function<Supplier<List<T>>, T> combiner;
	private final Map<Identifier, Entry<T>> codeListeners = new ConcurrentHashMap<>();
	private final Set<Identifier> registeredPhases = ConcurrentHashMap.newKeySet();
	private volatile Map<Identifier, Entry<T>> dataListeners = Map.of();
	private volatile Map<Identifier, List<T>> listenersByPhase = Map.of();

	public DynamicEventCallbackSourceImpl(Identifier id, CodecMap<T> codecs, Event<T> event, Function<Supplier<List<T>>, T> combiner) {
		this.id = Objects.requireNonNull(id, "id");
		this.files = FileToIdConverter.json(id.getNamespace() + "/" + id.getPath());
		this.codec = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.optionalFieldOf("phase", Event.DEFAULT_PHASE).forGetter(Entry::phase),
				codecs.mapCodec().forGetter(Entry::listener)
		).apply(instance, Entry::new));
		this.event = Objects.requireNonNull(event, "event");
		this.combiner = Objects.requireNonNull(combiner, "combiner");
	}

	public void register(Identifier id, T listener, Identifier phase) {
		this.codeListeners.put(Objects.requireNonNull(id, "id"), new Entry<>(Objects.requireNonNull(phase, "phase"), Objects.requireNonNull(listener, "listener")));
		this.rebuild();
	}

	@Override
	protected Map<Identifier, Entry<T>> prepare(SharedState state) {
		DynamicOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, state.get(ResourceLoader.REGISTRY_LOOKUP_KEY));
		Map<Identifier, Entry<T>> loaded = new HashMap<>();

		for (Map.Entry<Identifier, Resource> file : this.files.listMatchingResources(state.resourceManager()).entrySet()) {
			Identifier listenerId = this.files.fileToId(file.getKey());

			try (Reader reader = file.getValue().openAsReader()) {
				this.codec.parse(ops, JsonParser.parseReader(reader))
						.ifSuccess(entry -> loaded.put(listenerId, entry))
						.ifError(error -> LOGGER.error("Couldn't load {} listener {} from {}: {}", this.id, listenerId, file.getValue().sourcePackId(), error.message()));
			} catch (Exception e) {
				LOGGER.error("Couldn't load {} listener {} from {}", this.id, listenerId, file.getValue().sourcePackId(), e);
			}
		}

		return loaded;
	}

	@Override
	protected void apply(Map<Identifier, Entry<T>> loaded, SharedState state) {
		this.dataListeners = Map.copyOf(loaded);
		this.rebuild();
	}

	// Within a phase, listeners run in the order of their ids. A data pack listener replaces a code listener with the same id.
	private synchronized void rebuild() {
		Map<Identifier, Entry<T>> merged = new TreeMap<>(this.codeListeners);
		merged.putAll(this.dataListeners);

		Map<Identifier, List<T>> byPhase = new HashMap<>();
		merged.values().forEach(entry -> byPhase.computeIfAbsent(entry.phase(), phase -> new ArrayList<>()).add(entry.listener()));
		byPhase.replaceAll((phase, listeners) -> List.copyOf(listeners));
		this.listenersByPhase = Map.copyOf(byPhase);

		for (Identifier phase : byPhase.keySet()) {
			if (this.registeredPhases.add(phase)) {
				this.event.register(phase, this.combiner.apply(() -> this.listenersByPhase.getOrDefault(phase, List.of())));
			}
		}
	}

	public record Entry<T>(Identifier phase, T listener) {
	}
}
