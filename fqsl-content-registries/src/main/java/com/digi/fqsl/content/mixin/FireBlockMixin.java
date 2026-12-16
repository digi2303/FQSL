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
package com.digi.fqsl.content.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.digi.fqsl.content.api.BlockContentRegistries;

@Mixin(FireBlock.class)
abstract class FireBlockMixin {
	@WrapMethod(method = "getIgniteOdds(Lnet/minecraft/world/level/block/state/BlockState;)I")
	private int useFlammableIgniteOdds(BlockState state, Operation<Integer> original) {
		return BlockContentRegistries.FLAMMABLE.get(state.getBlock())
				.map(entry -> isWaterlogged(state) ? 0 : entry.igniteOdds())
				.orElseGet(() -> original.call(state));
	}

	@WrapMethod(method = "getBurnOdds")
	private int useFlammableBurnOdds(BlockState state, Operation<Integer> original) {
		return BlockContentRegistries.FLAMMABLE.get(state.getBlock())
				.map(entry -> isWaterlogged(state) ? 0 : entry.burnOdds())
				.orElseGet(() -> original.call(state));
	}

	private static boolean isWaterlogged(BlockState state) {
		return state.getValueOrElse(BlockStateProperties.WATERLOGGED, false);
	}
}
