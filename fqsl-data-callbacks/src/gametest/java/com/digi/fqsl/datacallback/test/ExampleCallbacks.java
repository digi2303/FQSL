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

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import com.digi.fqsl.datacallback.api.CodecMap;
import com.digi.fqsl.datacallback.api.DynamicEventCallbackSource;
import com.digi.fqsl.datacallback.api.predicate.CodecAwarePredicate;

public final class ExampleCallbacks implements ModInitializer {
	public static final Identifier LATE = Identifier.fromNamespaceAndPath("example", "late");
	public static final Event<StackModifier> MODIFY_STACK = EventFactory.createWithPhases(StackModifier.class, listeners -> (stack, log) -> {
		for (StackModifier listener : listeners) {
			listener.modify(stack, log);
		}
	}, Event.DEFAULT_PHASE, LATE);
	public static final CodecMap<CodecAwarePredicate<ItemStack>> STACK_PREDICATES = CodecAwarePredicate.createCodecMap();
	public static final CodecMap<StackModifier> STACK_MODIFIERS = new CodecMap<>();
	public static DynamicEventCallbackSource<StackModifier> source;

	@Override
	public void onInitialize() {
		STACK_PREDICATES.register(IsItemPredicate.CODEC_ID, IsItemPredicate.CODEC);
		STACK_MODIFIERS.register(LogModifier.CODEC_ID, LogModifier.CODEC);

		source = DynamicEventCallbackSource.create(Identifier.fromNamespaceAndPath("example", "stack_modifiers"), STACK_MODIFIERS, MODIFY_STACK, listeners -> (stack, log) -> {
			for (StackModifier listener : listeners.get()) {
				listener.modify(stack, log);
			}
		});
		source.register(Identifier.fromNamespaceAndPath("example", "b_code"), (stack, log) -> log.add("code"));
		source.register(Identifier.fromNamespaceAndPath("example", "override"), (stack, log) -> log.add("code override"));
	}
}
