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
package com.digi.fqsl.effect.impl;

import org.jetbrains.annotations.ApiStatus;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;

@ApiStatus.Internal
public final class StatusEffectsInit implements ModInitializer {
	@Override
	public void onInitialize() {
		ServerMobEffectEvents.ALLOW_EARLY_REMOVE.register((effect, entity, context) ->
				effect.getEffect().value().shouldRemove(entity, effect, EffectRemovalImpl.currentReason()));
	}
}
