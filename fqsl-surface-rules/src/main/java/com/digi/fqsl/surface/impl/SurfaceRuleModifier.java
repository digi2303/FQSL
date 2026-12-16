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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.material.rule.SequenceRule;

import com.digi.fqsl.surface.api.MaterialRuleAddition;
import com.digi.fqsl.surface.api.SurfaceRuleEvents;

@ApiStatus.Internal
public final class SurfaceRuleModifier {
	private SurfaceRuleModifier() {
	}

	public static MaterialRule modify(Holder<NoiseGeneratorSettings> settings, HolderLookup.Provider registries) {
		SurfaceRuleContextImpl context = fireEvents(settings, registries);
		List<MaterialRule> rules = new ArrayList<>(context.materialRules());
		applyAdditions(settings, registries, rules);
		return new SequenceRule(List.copyOf(rules));
	}

	private static SurfaceRuleContextImpl fireEvents(Holder<NoiseGeneratorSettings> settings, HolderLookup.Provider registries) {
		if (settings.is(NoiseGeneratorSettings.OVERWORLD) || settings.is(NoiseGeneratorSettings.LARGE_BIOMES) || settings.is(NoiseGeneratorSettings.AMPLIFIED)) {
			return fireOverworld(new SurfaceRuleContextImpl.Overworld(settings, registries, true, false, true));
		} else if (settings.is(NoiseGeneratorSettings.CAVES)) {
			return fireOverworld(new SurfaceRuleContextImpl.Overworld(settings, registries, false, true, true));
		} else if (settings.is(NoiseGeneratorSettings.FLOATING_ISLANDS)) {
			return fireOverworld(new SurfaceRuleContextImpl.Overworld(settings, registries, false, false, false));
		} else if (settings.is(NoiseGeneratorSettings.NETHER)) {
			SurfaceRuleContextImpl.Nether context = new SurfaceRuleContextImpl.Nether(settings, registries);
			SurfaceRuleEvents.MODIFY_NETHER.invoker().modifyNetherRules(context);
			return context;
		} else if (settings.is(NoiseGeneratorSettings.END)) {
			SurfaceRuleContextImpl.TheEnd context = new SurfaceRuleContextImpl.TheEnd(settings, registries);
			SurfaceRuleEvents.MODIFY_THE_END.invoker().modifyTheEndRules(context);
			return context;
		}

		SurfaceRuleContextImpl context = new SurfaceRuleContextImpl(settings, registries);
		SurfaceRuleEvents.MODIFY_GENERIC.invoker().modifyGenericRules(context);
		return context;
	}

	private static SurfaceRuleContextImpl fireOverworld(SurfaceRuleContextImpl.Overworld context) {
		SurfaceRuleEvents.MODIFY_OVERWORLD.invoker().modifyOverworldRules(context);
		return context;
	}

	private static void applyAdditions(Holder<NoiseGeneratorSettings> settings, HolderLookup.Provider registries, List<MaterialRule> rules) {
		List<Holder.Reference<MaterialRuleAddition>> additions = registries.lookupOrThrow(MaterialRuleAddition.REGISTRY_KEY)
				.listElements()
				.filter(addition -> addition.value().settings().contains(settings))
				.sorted(Comparator.comparing(addition -> addition.key().identifier()))
				.toList();

		List<MaterialRule> prepended = new ArrayList<>();

		for (Holder.Reference<MaterialRuleAddition> addition : additions) {
			if (addition.value().append()) {
				rules.add(addition.value().rule());
			} else {
				prepended.add(addition.value().rule());
			}
		}

		rules.addAll(0, prepended);
	}
}
