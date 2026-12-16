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

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

import com.digi.fqsl.item.api.RecipeRemainderLocation;
import com.digi.fqsl.item.impl.RecipeRemaindersImpl;

@Mixin(AbstractFurnaceBlockEntity.class)
abstract class AbstractFurnaceBlockEntityMixin {
	@WrapMethod(method = "consumeFuel")
	private static void atFurnaceFuel(ServerLevel level, BlockPos pos, NonNullList<ItemStack> items, ItemStack fuel, Operation<Void> original) {
		RecipeRemaindersImpl.at(RecipeRemainderLocation.FURNACE_FUEL, () -> original.call(level, pos, items, fuel));
	}

	@WrapOperation(method = "serverTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/NonNullList;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V"))
	private static void returnInputRemainder(NonNullList<ItemStack> items, ItemStack input, ItemStack result, Operation<Void> original, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos) {
		ItemStack consumed = input.copy();
		original.call(items, input, result);
		ItemStackTemplate remainder = RecipeRemainderLocation.FURNACE_INPUT.getRemainder(consumed);

		if (remainder == null) {
			return;
		}

		if (items.get(0).isEmpty()) {
			items.set(0, remainder.create());
		} else {
			Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), remainder.create());
		}
	}
}
