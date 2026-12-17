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

import com.mojang.serialization.MapCodec;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.digi.fqsl.datacallback.api.predicate.CodecAwarePredicate;

public record IsItemPredicate(Holder<Item> item) implements CodecAwarePredicate<ItemStack> {
	public static final Identifier CODEC_ID = Identifier.fromNamespaceAndPath("example", "is_item");
	public static final MapCodec<IsItemPredicate> CODEC = BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").xmap(IsItemPredicate::new, IsItemPredicate::item);

	@Override
	public boolean test(ItemStack stack) {
		return stack.is(this.item);
	}

	@Override
	public Identifier codecId() {
		return CODEC_ID;
	}
}
