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
package com.digi.fqsl.content.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.ExtraCodecs;

public record FlammableBlockEntry(int igniteOdds, int burnOdds) {
	public static final Codec<FlammableBlockEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf("ignite_odds").forGetter(FlammableBlockEntry::igniteOdds),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf("burn_odds").forGetter(FlammableBlockEntry::burnOdds)
	).apply(instance, FlammableBlockEntry::new));

	public FlammableBlockEntry {
		if (igniteOdds < 0 || burnOdds < 0) {
			throw new IllegalArgumentException("Flammability odds can't be negative: ignite " + igniteOdds + ", burn " + burnOdds);
		}
	}
}
