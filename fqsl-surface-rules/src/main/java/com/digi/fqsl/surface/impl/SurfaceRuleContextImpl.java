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
import java.util.List;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;

import com.digi.fqsl.surface.api.SurfaceRuleContext;

@ApiStatus.Internal
class SurfaceRuleContextImpl implements SurfaceRuleContext {
	private final List<MaterialRule> materialRules = new ArrayList<>();
	private final Holder<NoiseGeneratorSettings> settings;
	private final HolderLookup.Provider registries;

	SurfaceRuleContextImpl(Holder<NoiseGeneratorSettings> settings, HolderLookup.Provider registries) {
		this.settings = settings;
		this.registries = registries;
		this.materialRules.add(original(settings.value().materialRule()));
	}

	private static MaterialRule original(Holder<MaterialRule> rule) {
		return rule instanceof Holder.Reference<MaterialRule> reference ? new MaterialRule.HolderHolder(reference) : rule.value();
	}

	@Override
	public List<MaterialRule> materialRules() {
		return this.materialRules;
	}

	@Override
	public Holder<NoiseGeneratorSettings> settings() {
		return this.settings;
	}

	@Override
	public HolderLookup.Provider registries() {
		return this.registries;
	}

	static final class Overworld extends SurfaceRuleContextImpl implements SurfaceRuleContext.Overworld {
		private final boolean surface;
		private final boolean bedrockRoof;
		private final boolean bedrockFloor;

		Overworld(Holder<NoiseGeneratorSettings> settings, HolderLookup.Provider registries, boolean surface, boolean bedrockRoof, boolean bedrockFloor) {
			super(settings, registries);
			this.surface = surface;
			this.bedrockRoof = bedrockRoof;
			this.bedrockFloor = bedrockFloor;
		}

		@Override
		public boolean hasSurface() {
			return this.surface;
		}

		@Override
		public boolean hasBedrockRoof() {
			return this.bedrockRoof;
		}

		@Override
		public boolean hasBedrockFloor() {
			return this.bedrockFloor;
		}
	}

	static final class Nether extends SurfaceRuleContextImpl implements SurfaceRuleContext.Nether {
		Nether(Holder<NoiseGeneratorSettings> settings, HolderLookup.Provider registries) {
			super(settings, registries);
		}
	}

	static final class TheEnd extends SurfaceRuleContextImpl implements SurfaceRuleContext.TheEnd {
		TheEnd(Holder<NoiseGeneratorSettings> settings, HolderLookup.Provider registries) {
			super(settings, registries);
		}
	}
}
