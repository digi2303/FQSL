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
package com.digi.fqsl.datafixer.impl;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.loader.api.FabricLoader;

@ApiStatus.Internal
public final class ModDataFixersImpl {
	public static final String VERSIONS_KEY = "fqsl:DataVersions";

	private static final Map<String, Entry> REGISTERED = new TreeMap<>();
	private static volatile @Nullable Map<String, Entry> fixers;

	private ModDataFixersImpl() {
	}

	public static synchronized void register(String modId, int currentVersion, DataFixer fixer) {
		if (fixers != null) {
			throw new IllegalStateException("Can't register a data fixer for " + modId + ": data has already been fixed. Register data fixers in your mod initializer.");
		}

		if (!FabricLoader.getInstance().isModLoaded(modId)) {
			throw new IllegalArgumentException("Can't register a data fixer for " + modId + ": no mod with that id is loaded");
		}

		if (currentVersion < 0) {
			throw new IllegalArgumentException("The data version of " + modId + " can't be negative, got " + currentVersion);
		}

		if (REGISTERED.putIfAbsent(modId, new Entry(fixer, currentVersion)) != null) {
			throw new IllegalArgumentException(modId + " already has a data fixer");
		}
	}

	private static Map<String, Entry> fixers() {
		Map<String, Entry> frozen = fixers;

		if (frozen == null) {
			synchronized (ModDataFixersImpl.class) {
				if (fixers == null) {
					fixers = Collections.unmodifiableMap(new TreeMap<>(REGISTERED));
				}

				frozen = fixers;
			}
		}

		return frozen;
	}

	public static int currentVanillaVersion() {
		return SharedConstants.getCurrentVersion().dataVersion().version();
	}

	public static int storedVersion(Dynamic<?> data, String modId) {
		return data.get(VERSIONS_KEY).get(modId).asInt(0);
	}

	public static <T> Dynamic<T> fix(DSL.TypeReference type, Dynamic<?> unfixed, Dynamic<T> data) {
		Map<String, Entry> fixers = fixers();

		if (fixers.isEmpty()) {
			return data;
		}

		Dynamic<T> fixed = data;

		for (Map.Entry<String, Entry> entry : fixers.entrySet()) {
			int stored = storedVersion(unfixed, entry.getKey());

			if (stored < entry.getValue().currentVersion()) {
				fixed = entry.getValue().fixer().update(type, fixed, stored, entry.getValue().currentVersion());
			}
		}

		return stamp(fixed);
	}

	public static CompoundTag fix(DSL.TypeReference type, CompoundTag tag) {
		Dynamic<Tag> data = new Dynamic<>(NbtOps.INSTANCE, tag);
		return (CompoundTag) fix(type, data, data).getValue();
	}

	public static boolean isOutdated(CompoundTag tag) {
		Dynamic<?> data = new Dynamic<>(NbtOps.INSTANCE, tag);

		for (Map.Entry<String, Entry> entry : fixers().entrySet()) {
			if (storedVersion(data, entry.getKey()) < entry.getValue().currentVersion()) {
				return true;
			}
		}

		return false;
	}

	public static <T> Dynamic<T> stamp(Dynamic<T> data) {
		Map<String, Entry> fixers = fixers();

		if (fixers.isEmpty() || data.getMapValues().isError()) {
			return data;
		}

		Dynamic<T> versions = data.get(VERSIONS_KEY).orElseEmptyMap();

		for (Map.Entry<String, Entry> entry : fixers.entrySet()) {
			versions = versions.set(entry.getKey(), versions.createInt(entry.getValue().currentVersion()));
		}

		return data.set(VERSIONS_KEY, versions);
	}

	public static void stamp(CompoundTag tag) {
		Map<String, Entry> fixers = fixers();

		if (fixers.isEmpty()) {
			return;
		}

		CompoundTag versions = tag.getCompoundOrEmpty(VERSIONS_KEY).copy();
		fixers.forEach((modId, entry) -> versions.putInt(modId, entry.currentVersion()));
		tag.put(VERSIONS_KEY, versions);
	}

	public static void stamp(ValueOutput output) {
		Map<String, Entry> fixers = fixers();

		if (!fixers.isEmpty()) {
			ValueOutput versions = output.child(VERSIONS_KEY);
			fixers.forEach((modId, entry) -> versions.putInt(modId, entry.currentVersion()));
		}
	}

	private record Entry(DataFixer fixer, int currentVersion) {
	}
}
