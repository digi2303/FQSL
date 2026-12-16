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
package com.digi.fqsl.spawndata.impl.client;

import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;

import net.minecraft.world.entity.Entity;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.digi.fqsl.base.impl.Fqsl;
import com.digi.fqsl.spawndata.api.ExtendedSpawnDataEntity;
import com.digi.fqsl.spawndata.impl.SpawnDataPayload;

@ApiStatus.Internal
public final class EntitySpawnDataClientInit implements ClientModInitializer {
	private static final Logger LOGGER = Fqsl.logger("Entity Spawn Data");

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(SpawnDataPayload.TYPE, (payload, context) -> {
			Entity entity = context.client().level.getEntity(payload.entityId());

			if (entity instanceof ExtendedSpawnDataEntity extended) {
				payload.read(entity, extended, entity.registryAccess());
			} else {
				LOGGER.error("Received spawn data for entity {}, which is {}", payload.entityId(), entity == null ? "not loaded" : entity + ", not an ExtendedSpawnDataEntity");
			}
		});
	}
}
