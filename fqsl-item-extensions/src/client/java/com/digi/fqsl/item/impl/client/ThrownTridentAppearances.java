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
package com.digi.fqsl.item.impl.client;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import com.digi.fqsl.item.api.client.ThrownTridentAppearance;

@ApiStatus.Internal
public final class ThrownTridentAppearances {
	public static final RenderStateDataKey<ThrownTridentAppearance> APPEARANCE = RenderStateDataKey.create(() -> "FQSL thrown trident appearance");
	private static final Map<Item, ThrownTridentAppearance> APPEARANCES = new ConcurrentHashMap<>();
	private static volatile boolean modelsBaked;

	private ThrownTridentAppearances() {
	}

	public static void register(Item item, ThrownTridentAppearance appearance) {
		if (modelsBaked) {
			throw new IllegalStateException("Can't register a thrown trident appearance for " + BuiltInRegistries.ITEM.getKey(item) + ": the trident renderer is already built. Register appearances while your mod initializes on the client.");
		}

		ThrownTridentAppearance previous = APPEARANCES.putIfAbsent(item, appearance);

		if (previous != null) {
			throw new IllegalArgumentException("A thrown trident appearance for " + BuiltInRegistries.ITEM.getKey(item) + " is already registered: " + previous);
		}
	}

	public static ThrownTridentAppearance get(Item item) {
		return APPEARANCES.getOrDefault(item, ThrownTridentAppearance.DEFAULT);
	}

	public static Map<ModelLayerLocation, TridentModel> bakeModels(EntityRendererProvider.Context context) {
		modelsBaked = true;
		Map<ModelLayerLocation, TridentModel> models = new HashMap<>();

		for (ThrownTridentAppearance appearance : APPEARANCES.values()) {
			models.computeIfAbsent(appearance.model(), layer -> new TridentModel(context.bakeLayer(layer)));
		}

		return Map.copyOf(models);
	}
}
