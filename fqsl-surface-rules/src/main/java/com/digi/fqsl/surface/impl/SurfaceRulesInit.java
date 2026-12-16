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
package com.digi.fqsl.surface.impl;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;

import com.digi.fqsl.surface.api.MaterialRuleAddition;

@ApiStatus.Internal
public final class SurfaceRulesInit implements ModInitializer {
	@Override
	public void onInitialize() {
		DynamicRegistries.register(MaterialRuleAddition.REGISTRY_KEY, MaterialRuleAddition.CODEC);

		ServerLevelEvents.LOAD.register((server, level) -> {
			if (level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator generator) {
				((MaterialRuleOverride) (Object) generator).fqsl$setMaterialRule(SurfaceRuleModifier.modify(generator.generatorSettings(), server.registryAccess()));
			}
		});
	}
}
