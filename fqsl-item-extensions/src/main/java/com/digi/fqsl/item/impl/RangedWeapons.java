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
package com.digi.fqsl.item.impl;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;

@ApiStatus.Internal
public final class RangedWeapons {
	private RangedWeapons() {
	}

	// Vanilla checks for the bow, crossbow and trident items by identity, which leaves out every modded subclass.
	public static boolean isSubclassOf(ItemStack stack, Object item) {
		return item == Items.BOW && stack.getItem() instanceof BowItem
				|| item == Items.CROSSBOW && stack.getItem() instanceof CrossbowItem
				|| item == Items.TRIDENT && stack.getItem() instanceof TridentItem;
	}

	public static boolean isHoldingSubclassOf(LivingEntity entity, Item item) {
		return entity.isHolding(stack -> isSubclassOf(stack, item));
	}
}
