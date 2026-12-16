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
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;

import com.digi.fqsl.item.api.RecipeRemainderLocation;
import com.digi.fqsl.item.impl.RecipeRemaindersImpl;

@Mixin(BrewingStandBlockEntity.class)
abstract class BrewingStandBlockEntityMixin {
	@WrapMethod(method = "doBrew")
	private static void atBrewingIngredient(ServerLevel level, BlockPos pos, BrewingStandBlockEntity entity, Operation<Void> original) {
		RecipeRemaindersImpl.at(RecipeRemainderLocation.BREWING_INGREDIENT, () -> original.call(level, pos, entity));
	}
}
