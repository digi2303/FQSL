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
package com.digi.fqsl.datacallback.api.predicate;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.resources.Identifier;

public record AndPredicate<T>(List<CodecAwarePredicate<T>> values) implements CodecAwarePredicate<T> {
	public static final Identifier CODEC_ID = Identifier.fromNamespaceAndPath("fqsl", "and");

	public AndPredicate {
		values = List.copyOf(values);
	}

	static <T> MapCodec<AndPredicate<T>> codec(Codec<CodecAwarePredicate<T>> predicateCodec) {
		return predicateCodec.listOf().fieldOf("values").xmap(AndPredicate::new, AndPredicate::values);
	}

	@Override
	public boolean test(T value) {
		return this.values.stream().allMatch(predicate -> predicate.test(value));
	}

	@Override
	public Identifier codecId() {
		return CODEC_ID;
	}
}
