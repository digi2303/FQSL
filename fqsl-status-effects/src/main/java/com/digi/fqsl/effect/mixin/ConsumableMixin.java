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
package com.digi.fqsl.effect.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;

import com.digi.fqsl.effect.api.EffectRemovalReason;
import com.digi.fqsl.effect.impl.EffectRemovalImpl;

@Mixin(Consumable.class)
abstract class ConsumableMixin {
	@WrapMethod(method = "onConsume")
	private ItemStack setReason(Level level, LivingEntity user, ItemStack stack, Operation<ItemStack> original) {
		return EffectRemovalImpl.withReason(EffectRemovalReason.CONSUMED_ITEM, () -> original.call(level, user, stack));
	}
}
