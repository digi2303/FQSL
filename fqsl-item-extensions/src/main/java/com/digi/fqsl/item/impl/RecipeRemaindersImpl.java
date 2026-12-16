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

import java.util.Set;
import java.util.function.Supplier;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import com.digi.fqsl.item.api.CustomItemSetting;
import com.digi.fqsl.item.api.RecipeRemainderLocation;
import com.digi.fqsl.item.api.RecipeRemainderProvider;

@ApiStatus.Internal
public final class RecipeRemaindersImpl {
	public static final CustomItemSetting<@Nullable RecipeRemainderProvider> PROVIDER = CustomItemSetting.create((RecipeRemainderProvider) null);

	// Fabric API asks items for these through FabricItem.getCraftingRemainder(ItemStack), so items that override it keep working.
	private static final Set<RecipeRemainderLocation> CRAFTING_REMAINDER_LOCATIONS = Set.of(
			RecipeRemainderLocation.CRAFTING,
			RecipeRemainderLocation.FURNACE_FUEL,
			RecipeRemainderLocation.BREWING_INGREDIENT
	);
	private static final ThreadLocal<RecipeRemainderLocation> CURRENT_LOCATION = ThreadLocal.withInitial(() -> RecipeRemainderLocation.CRAFTING);

	private RecipeRemaindersImpl() {
	}

	public static @Nullable ItemStackTemplate getRemainder(ItemStack consumed, RecipeRemainderLocation location) {
		if (CRAFTING_REMAINDER_LOCATIONS.contains(location)) {
			return at(location, consumed::getCraftingRemainder);
		}

		RecipeRemainderProvider provider = PROVIDER.get(consumed.getItem());
		return provider != null ? provider.getRemainder(consumed, location) : null;
	}

	public static @Nullable ItemStackTemplate getCraftingRemainder(Item item, ItemStack consumed) {
		RecipeRemainderProvider provider = PROVIDER.get(item);
		return provider != null ? provider.getRemainder(consumed, CURRENT_LOCATION.get()) : item.getCraftingRemainder();
	}

	public static <T> T at(RecipeRemainderLocation location, Supplier<T> action) {
		RecipeRemainderLocation previous = CURRENT_LOCATION.get();
		CURRENT_LOCATION.set(location);

		try {
			return action.get();
		} finally {
			CURRENT_LOCATION.set(previous);
		}
	}

	// Works like the crafting result slot: the remainder takes the consumed item's place if it can, and goes to the player otherwise.
	public static void returnToSlot(Player player, Slot slot, ItemStack consumed, RecipeRemainderLocation location) {
		ItemStackTemplate template = getRemainder(consumed, location);

		if (template == null) {
			return;
		}

		ItemStack remainder = template.create();
		ItemStack current = slot.getItem();

		if (current.isEmpty()) {
			slot.set(remainder);
		} else if (ItemStack.isSameItemSameComponents(current, remainder) && current.getCount() + remainder.getCount() <= current.getMaxStackSize()) {
			remainder.grow(current.getCount());
			slot.set(remainder);
		} else if (!player.getInventory().add(remainder)) {
			player.drop(remainder, false, Prediction.PREDICTED);
		}
	}
}
