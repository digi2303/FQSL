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
package com.digi.fqsl.item.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;

import com.digi.fqsl.item.api.RecipeRemainderLocation;
import com.digi.fqsl.item.impl.RecipeRemaindersImpl;

@Mixin(SmithingMenu.class)
abstract class SmithingMenuMixin {
	@WrapOperation(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/SmithingMenu;shrinkStackInSlot(I)V"))
	private void returnRemainder(SmithingMenu menu, int index, Operation<Void> original, @Local(argsOnly = true) Player player) {
		// The template, base and addition slots are the menu's first three slots.
		Slot slot = menu.getSlot(index);
		ItemStack consumed = slot.getItem().copy();
		original.call(menu, index);

		if (!consumed.isEmpty()) {
			RecipeRemaindersImpl.returnToSlot(player, slot, consumed, switch (index) {
				case 0 -> RecipeRemainderLocation.SMITHING_TEMPLATE;
				case 1 -> RecipeRemainderLocation.SMITHING_BASE;
				default -> RecipeRemainderLocation.SMITHING_ADDITION;
			});
		}
	}
}
