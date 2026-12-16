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
package com.digi.fqsl.spawndata.test;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public final class ExampleSpawnData implements ModInitializer {
	public static final ResourceKey<EntityType<?>> BALLOON_KEY = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("example", "balloon"));
	public static final EntityType<Balloon> BALLOON = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			BALLOON_KEY,
			EntityType.Builder.of(Balloon::new, MobCategory.MISC).sized(0.8F, 0.8F).build(BALLOON_KEY)
	);

	@Override
	public void onInitialize() {
		FabricDefaultAttributeRegistry.register(BALLOON, Mob.createMobAttributes());
	}
}
