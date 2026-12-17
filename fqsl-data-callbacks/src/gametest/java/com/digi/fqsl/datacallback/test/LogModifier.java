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
package com.digi.fqsl.datacallback.test;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import com.digi.fqsl.datacallback.api.predicate.AlwaysPredicate;
import com.digi.fqsl.datacallback.api.predicate.CodecAwarePredicate;

public record LogModifier(String message, CodecAwarePredicate<ItemStack> condition) implements StackModifier {
	public static final Identifier CODEC_ID = Identifier.fromNamespaceAndPath("example", "log");
	public static final MapCodec<LogModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.fieldOf("message").forGetter(LogModifier::message),
			ExampleCallbacks.STACK_PREDICATES.codec().optionalFieldOf("condition", new AlwaysPredicate<>()).forGetter(LogModifier::condition)
	).apply(instance, LogModifier::new));

	@Override
	public void modify(ItemStack stack, List<String> log) {
		if (this.condition.test(stack)) {
			log.add(this.message);
		}
	}

	@Override
	public Identifier codecId() {
		return CODEC_ID;
	}
}
