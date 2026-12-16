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
package com.digi.fqsl.surface.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;

import com.digi.fqsl.base.impl.Fqsl;

public record MaterialRuleAddition(HolderSet<NoiseGeneratorSettings> settings, MaterialRule rule, boolean append) {
	public static final ResourceKey<Registry<MaterialRuleAddition>> REGISTRY_KEY = ResourceKey.createRegistryKey(Fqsl.id("material_rule_addition"));

	public static final Codec<MaterialRuleAddition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			RegistryCodecs.holderSet(Registries.NOISE_SETTINGS).fieldOf("settings").forGetter(MaterialRuleAddition::settings),
			MaterialRule.CODEC.fieldOf("rule").forGetter(MaterialRuleAddition::rule),
			Codec.BOOL.optionalFieldOf("append", false).forGetter(MaterialRuleAddition::append)
	).apply(instance, MaterialRuleAddition::new));
}
