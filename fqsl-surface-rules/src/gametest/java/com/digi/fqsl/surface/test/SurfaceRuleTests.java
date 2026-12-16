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

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.material.condition.BiomeCondition;
import net.minecraft.world.level.levelgen.material.rule.ConditionRule;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.material.rule.SequenceRule;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.surface.impl.SurfaceRuleModifier;

public final class SurfaceRuleTests {
	@GameTest
	public void overworldRulesComeBeforeTheOriginal(GameTestHelper helper) {
		List<MaterialRule> rules = rules(helper, NoiseGeneratorSettings.OVERWORLD);

		helper.assertTrue(isDesertRule(rules.getFirst()), "The desert rule, added by the last listener, should come first, got " + rules.getFirst());
		helper.assertValueEqual(rules.get(1), ExampleSurfaceRules.RED_SAND_PEAKS, "second overworld rule");
		helper.assertValueEqual(rules.get(2), ExampleSurfaceRules.OVERWORLD_GLASS_BAND, "third overworld rule");
		helper.assertTrue(isOriginal(rules.getLast(), NoiseGeneratorSettings.OVERWORLD), "The original overworld rule should come last, got " + rules.getLast());
		helper.succeed();
	}

	@GameTest
	public void removePhaseRunsAfterAdding(GameTestHelper helper) {
		helper.assertFalse(rules(helper, NoiseGeneratorSettings.OVERWORLD).contains(ExampleSurfaceRules.REMOVED_RULE), "The rule removed in the remove phase is still there");
		helper.succeed();
	}

	@GameTest
	public void cavesFireOverworldWithoutSurface(GameTestHelper helper) {
		List<MaterialRule> rules = rules(helper, NoiseGeneratorSettings.CAVES);

		helper.assertTrue(rules.contains(ExampleSurfaceRules.OVERWORLD_GLASS_BAND), "Caves should fire the overworld event");
		helper.assertFalse(rules.contains(ExampleSurfaceRules.RED_SAND_PEAKS), "Caves have no surface, so the surface rule should be skipped");
		helper.assertFalse(rules.contains(ExampleSurfaceRules.GENERIC_MARKER), "Caves should not fire the generic event");
		helper.succeed();
	}

	@GameTest
	public void dataAdditionsComeBeforeCodeRules(GameTestHelper helper) {
		List<MaterialRule> rules = rules(helper, NoiseGeneratorSettings.NETHER);

		helper.assertValueEqual(rules, List.of(ExampleSurfaceRules.NETHER_TINTED_GLASS_BAND, ExampleSurfaceRules.NETHER_GLASS_BAND, rules.getLast()), "nether rules");
		helper.assertTrue(isOriginal(rules.getLast(), NoiseGeneratorSettings.NETHER), "The original nether rule should come last");
		helper.succeed();
	}

	@GameTest
	public void appendedDataAdditionsComeLast(GameTestHelper helper) {
		List<MaterialRule> rules = rules(helper, NoiseGeneratorSettings.END);

		helper.assertValueEqual(rules.getFirst(), ExampleSurfaceRules.END_GLASS_BAND, "first end rule");
		helper.assertValueEqual(rules.getLast(), ExampleSurfaceRules.OBSIDIAN_FALLBACK, "last end rule");
		helper.succeed();
	}

	@GameTest
	public void otherSettingsFireGeneric(GameTestHelper helper) {
		Holder<NoiseGeneratorSettings> overworld = settings(helper, NoiseGeneratorSettings.OVERWORLD);
		List<MaterialRule> rules = sequence(SurfaceRuleModifier.modify(Holder.direct(overworld.value()), helper.getLevel().registryAccess()));

		helper.assertValueEqual(rules.getFirst(), ExampleSurfaceRules.GENERIC_MARKER, "first generic rule");
		helper.assertFalse(rules.contains(ExampleSurfaceRules.OVERWORLD_GLASS_BAND), "Unknown settings should not fire the overworld event");
		helper.succeed();
	}

	private static List<MaterialRule> rules(GameTestHelper helper, ResourceKey<NoiseGeneratorSettings> key) {
		return sequence(SurfaceRuleModifier.modify(settings(helper, key), helper.getLevel().registryAccess()));
	}

	private static Holder<NoiseGeneratorSettings> settings(GameTestHelper helper, ResourceKey<NoiseGeneratorSettings> key) {
		return helper.getLevel().registryAccess().lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(key);
	}

	private static List<MaterialRule> sequence(MaterialRule rule) {
		return ((SequenceRule) rule).sequence();
	}

	private static boolean isOriginal(MaterialRule rule, ResourceKey<NoiseGeneratorSettings> key) {
		return rule instanceof MaterialRule.HolderHolder(Holder<MaterialRule> holder) && holder.is(key.identifier());
	}

	private static boolean isDesertRule(MaterialRule rule) {
		return rule instanceof ConditionRule(BiomeCondition(HolderSet<Biome> biomes), _) && biomes.stream().anyMatch(biome -> biome.is(Biomes.DESERT));
	}
}
