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
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.Holder;
import net.minecraft.server.commands.EffectCommands;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

import com.digi.fqsl.effect.api.EffectRemovalReason;
import com.digi.fqsl.effect.impl.EffectRemovalImpl;

@Mixin(EffectCommands.class)
abstract class EffectCommandsMixin {
	@WrapMethod(method = "removeEffects")
	private static int setOneReason(Iterable<Holder<MobEffect>> effects, LivingEntity target, Operation<Integer> original) {
		return EffectRemovalImpl.withReason(EffectRemovalReason.COMMAND_ONE, () -> original.call(effects, target));
	}

	@WrapOperation(method = "clearEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
	private static boolean setAllReason(LivingEntity target, Operation<Boolean> original) {
		return EffectRemovalImpl.withReason(EffectRemovalReason.COMMAND_ALL, () -> original.call(target));
	}
}
