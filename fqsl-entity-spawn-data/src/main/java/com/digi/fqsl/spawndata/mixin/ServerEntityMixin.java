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
package com.digi.fqsl.spawndata.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import com.digi.fqsl.spawndata.api.ExtendedSpawnDataEntity;
import com.digi.fqsl.spawndata.impl.SpawnDataPayload;

@Mixin(ServerEntity.class)
abstract class ServerEntityMixin {
	@Shadow
	@Final
	private Entity entity;

	@SuppressWarnings("unchecked")
	@Inject(method = "sendPairingData", at = @At("TAIL"))
	private void sendSpawnData(ServerPlayer player, Consumer<Packet<ClientGamePacketListener>> broadcast, CallbackInfo ci) {
		if (this.entity instanceof ExtendedSpawnDataEntity extended && ServerPlayNetworking.canSend(player, SpawnDataPayload.TYPE)) {
			SpawnDataPayload payload = SpawnDataPayload.write(this.entity, extended, player.level().registryAccess());
			// The packet joins the entity's spawn bundle, which clients handle before the entity's first tick.
			broadcast.accept((Packet<ClientGamePacketListener>) (Packet<?>) ServerPlayNetworking.createClientboundPacket(payload));
		}
	}
}
