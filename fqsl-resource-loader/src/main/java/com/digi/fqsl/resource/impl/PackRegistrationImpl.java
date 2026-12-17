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
package com.digi.fqsl.resource.impl;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.resource.v1.pack.ModPackResources;

import com.digi.fqsl.resource.api.PackRegistrationEvents;

@ApiStatus.Internal
public final class PackRegistrationImpl {
	private static final Map<PackType, Event<PackRegistrationEvents.RegisterPacks>> DEFAULT_PACKS = events();
	private static final Map<PackType, Event<PackRegistrationEvents.RegisterPacks>> TOP_PACKS = events();
	// The resource manager handed to listeners is built from the same pack list, and mustn't get packs of its own.
	private static final ThreadLocal<Boolean> BUILDING_CONTEXT_MANAGER = ThreadLocal.withInitial(() -> false);

	private PackRegistrationImpl() {
	}

	private static Map<PackType, Event<PackRegistrationEvents.RegisterPacks>> events() {
		Map<PackType, Event<PackRegistrationEvents.RegisterPacks>> events = new EnumMap<>(PackType.class);

		for (PackType type : PackType.values()) {
			events.put(type, EventFactory.createArrayBacked(PackRegistrationEvents.RegisterPacks.class, listeners -> context -> {
				for (PackRegistrationEvents.RegisterPacks listener : listeners) {
					listener.registerPacks(context);
				}
			}));
		}

		return events;
	}

	public static Event<PackRegistrationEvents.RegisterPacks> defaultPacks(PackType type) {
		return DEFAULT_PACKS.get(Objects.requireNonNull(type, "type"));
	}

	public static Event<PackRegistrationEvents.RegisterPacks> topPacks(PackType type) {
		return TOP_PACKS.get(Objects.requireNonNull(type, "type"));
	}

	public static List<PackResources> addPacks(PackType type, List<PackResources> packs) {
		if (BUILDING_CONTEXT_MANAGER.get()) {
			return packs;
		}

		List<PackResources> defaultPacks = collect(DEFAULT_PACKS.get(type), type, packs);
		List<PackResources> topPacks = collect(TOP_PACKS.get(type), type, packs);

		if (defaultPacks.isEmpty() && topPacks.isEmpty()) {
			return packs;
		}

		List<PackResources> result = new ArrayList<>(packs.size() + defaultPacks.size() + topPacks.size());
		int builtIn = countBuiltIn(packs);
		result.addAll(packs.subList(0, builtIn));
		result.addAll(defaultPacks);
		result.addAll(packs.subList(builtIn, packs.size()));
		result.addAll(topPacks);
		return result;
	}

	// Vanilla and the mod packs Fabric API makes come first. User packs, feature packs and optional built-in packs follow.
	private static int countBuiltIn(List<PackResources> packs) {
		int count = 0;

		while (count < packs.size() && (packs.get(count).packId().equals("vanilla") || packs.get(count) instanceof ModPackResources)) {
			count++;
		}

		return count;
	}

	private static List<PackResources> collect(Event<PackRegistrationEvents.RegisterPacks> event, PackType type, List<PackResources> packs) {
		List<PackResources> added = new ArrayList<>();
		event.invoker().registerPacks(new Context(type, packs, added));
		return added;
	}

	private static final class Context implements PackRegistrationEvents.Context {
		private final PackType type;
		private final List<PackResources> packs;
		private final List<PackResources> added;
		private @Nullable ResourceManager resourceManager;

		private Context(PackType type, List<PackResources> packs, List<PackResources> added) {
			this.type = type;
			this.packs = packs;
			this.added = added;
		}

		@Override
		public PackType packType() {
			return this.type;
		}

		@Override
		public ResourceManager resourceManager() {
			if (this.resourceManager == null) {
				BUILDING_CONTEXT_MANAGER.set(true);

				try {
					this.resourceManager = new MultiPackResourceManager(this.type, this.packs);
				} finally {
					BUILDING_CONTEXT_MANAGER.set(false);
				}
			}

			return this.resourceManager;
		}

		@Override
		public void addPack(PackResources pack) {
			this.added.add(Objects.requireNonNull(pack, "pack"));
		}
	}
}
