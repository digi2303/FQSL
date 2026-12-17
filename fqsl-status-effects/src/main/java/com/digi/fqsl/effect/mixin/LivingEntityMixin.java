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

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import com.digi.fqsl.effect.api.EffectRemovalReason;
import com.digi.fqsl.effect.impl.EffectRemovalImpl;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@Shadow
	@Final
	private Map<Holder<MobEffect>, MobEffectInstance> activeEffects;

	@WrapMethod(method = "tickEffects")
	private void restoreReasonAfterTick(Operation<Void> original, @Share("outerReason") LocalRef<EffectRemovalReason> outerReason) {
		EffectRemovalReason outer = EffectRemovalImpl.currentReason();
		outerReason.set(outer);
		EffectRemovalImpl.withReason(outer, () -> original.call());
	}

	// An effect that runs out is removed right after its tick, so the reason stays set until the next effect ticks.
	@WrapOperation(method = "tickEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;tickServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Runnable;)Z"))
	private boolean markExpired(MobEffectInstance effect, ServerLevel level, LivingEntity entity, Runnable onUpdate, Operation<Boolean> original, @Share("outerReason") LocalRef<EffectRemovalReason> outerReason) {
		EffectRemovalImpl.setReason(outerReason.get());
		boolean stillActive = original.call(effect, level, entity, onUpdate);

		if (!stillActive) {
			EffectRemovalImpl.setReason(EffectRemovalReason.EXPIRED);
		}

		return stillActive;
	}

	// Effects a listener kept are put back after the map is cleared; they must not be reported as removed.
	@ModifyArg(method = "removeAllEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;onEffectsRemoved(Ljava/util/Collection;)V"))
	private Collection<MobEffectInstance> skipKeptEffects(Collection<MobEffectInstance> removed) {
		List<MobEffectInstance> actuallyRemoved = removed.stream().filter(effect -> this.activeEffects.get(effect.getEffect()) != effect).toList();
		return actuallyRemoved.size() == removed.size() ? removed : actuallyRemoved;
	}
}
