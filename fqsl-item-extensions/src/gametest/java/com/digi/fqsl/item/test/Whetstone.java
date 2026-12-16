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
package com.digi.fqsl.item.test;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

public class Whetstone extends Item {
	public Whetstone(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStackTemplate getCraftingRemainder(ItemStack stack) {
		ItemStack worn = stack.copyWithCount(1);
		worn.setDamageValue(worn.getDamageValue() + 1);
		return ItemStackTemplate.fromNonEmptyStack(worn);
	}
}
