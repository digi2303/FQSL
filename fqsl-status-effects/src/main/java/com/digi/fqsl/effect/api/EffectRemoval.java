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
package com.digi.fqsl.effect.api;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

import com.digi.fqsl.effect.impl.EffectRemovalImpl;

public final class EffectRemoval {
	private EffectRemoval() {
	}

	public static boolean removeEffect(LivingEntity entity, Holder<MobEffect> effect, EffectRemovalReason reason) {
		return EffectRemovalImpl.withReason(reason, () -> entity.removeEffect(effect));
	}

	public static boolean removeAllEffects(LivingEntity entity, EffectRemovalReason reason) {
		return EffectRemovalImpl.withReason(reason, entity::removeAllEffects);
	}

	public static EffectRemovalReason currentReason() {
		return EffectRemovalImpl.currentReason();
	}
}
