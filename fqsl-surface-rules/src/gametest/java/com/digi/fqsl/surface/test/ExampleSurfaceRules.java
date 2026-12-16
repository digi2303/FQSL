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
package com.digi.fqsl.surface.test;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import net.fabricmc.api.ModInitializer;

import com.digi.fqsl.surface.api.SurfaceRuleEvents;

public final class ExampleSurfaceRules implements ModInitializer {
	public static final MaterialRule OVERWORLD_GLASS_BAND = band(-9, Blocks.GLASS);
	public static final MaterialRule NETHER_GLASS_BAND = band(10, Blocks.GLASS);
	public static final MaterialRule NETHER_TINTED_GLASS_BAND = band(20, Blocks.TINTED_GLASS);
	public static final MaterialRule END_GLASS_BAND = band(58, Blocks.GLASS);
	public static final MaterialRule OBSIDIAN_FALLBACK = MaterialRules.state(Blocks.OBSIDIAN.defaultBlockState());

	public static final MaterialRule RED_SAND_PEAKS = MaterialRules.ifTrue(
			MaterialRules.abovePreliminarySurface(),
			MaterialRules.ifTrue(
					MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
					MaterialRules.ifTrue(MaterialRules.yBlockCheck(VerticalAnchor.absolute(120), 0), MaterialRules.state(Blocks.RED_SAND.defaultBlockState()))
			)
	);

	public static final MaterialRule GENERIC_MARKER = MaterialRules.state(Blocks.SPONGE.defaultBlockState());
	public static final MaterialRule REMOVED_RULE = MaterialRules.state(Blocks.TNT.defaultBlockState());

	@Override
	public void onInitialize() {
		SurfaceRuleEvents.MODIFY_OVERWORLD.register(context -> {
			context.materialRules().addFirst(REMOVED_RULE);
			context.materialRules().addFirst(OVERWORLD_GLASS_BAND);

			if (context.hasSurface()) {
				context.materialRules().addFirst(RED_SAND_PEAKS);
			}
		});

		SurfaceRuleEvents.MODIFY_OVERWORLD.register(context -> {
			HolderGetter<Biome> biomes = context.registries().lookupOrThrow(Registries.BIOME);

			context.materialRules().addFirst(MaterialRules.ifTrue(
					MaterialRules.isBiome(biomes, Biomes.DESERT),
					MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR), MaterialRules.state(Blocks.RED_SAND.defaultBlockState()))
			));
		});

		SurfaceRuleEvents.MODIFY_OVERWORLD.register(SurfaceRuleEvents.REMOVE_PHASE, context -> context.materialRules().remove(REMOVED_RULE));

		SurfaceRuleEvents.MODIFY_NETHER.register(context -> context.materialRules().addFirst(NETHER_GLASS_BAND));
		SurfaceRuleEvents.MODIFY_THE_END.register(context -> context.materialRules().addFirst(END_GLASS_BAND));
		SurfaceRuleEvents.MODIFY_GENERIC.register(context -> context.materialRules().addFirst(GENERIC_MARKER));
	}

	private static MaterialRule band(int y, Block block) {
		return MaterialRules.ifTrue(
				MaterialRules.yBlockCheck(VerticalAnchor.absolute(y), 0),
				MaterialRules.ifTrue(
						MaterialRules.not(MaterialRules.yBlockCheck(VerticalAnchor.absolute(y + 1), 0)),
						MaterialRules.state(block.defaultBlockState())
				)
		);
	}
}
