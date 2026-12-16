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
import net.minecraft.world.item.ItemStack;

import com.digi.fqsl.item.api.RecipeRemainderLocation;
import com.digi.fqsl.item.impl.RecipeRemaindersImpl;

@Mixin(targets = "net.minecraft.world.inventory.LoomMenu$6")
abstract class LoomResultSlotMixin {
	// The first slot taken from is the banner, the second is the dye.
	@WrapOperation(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;remove(I)Lnet/minecraft/world/item/ItemStack;", ordinal = 1))
	private ItemStack returnDyeRemainder(Slot dyeSlot, int amount, Operation<ItemStack> original, @Local(argsOnly = true) Player player) {
		ItemStack consumed = dyeSlot.getItem().copy();
		ItemStack removed = original.call(dyeSlot, amount);
		RecipeRemaindersImpl.returnToSlot(player, dyeSlot, consumed, RecipeRemainderLocation.LOOM_DYE);
		return removed;
	}
}
