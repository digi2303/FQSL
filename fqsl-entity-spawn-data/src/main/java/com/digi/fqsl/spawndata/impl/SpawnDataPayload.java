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
package com.digi.fqsl.spawndata.impl;

import io.netty.buffer.Unpooled;
import org.jetbrains.annotations.ApiStatus;

import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;

import com.digi.fqsl.base.impl.Fqsl;
import com.digi.fqsl.spawndata.api.ExtendedSpawnDataEntity;

@ApiStatus.Internal
public record SpawnDataPayload(int entityId, byte[] data) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SpawnDataPayload> TYPE = new CustomPacketPayload.Type<>(Fqsl.id("entity_spawn_data"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SpawnDataPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, SpawnDataPayload::entityId,
			ByteBufCodecs.BYTE_ARRAY, SpawnDataPayload::data,
			SpawnDataPayload::new
	);

	public static SpawnDataPayload write(Entity entity, ExtendedSpawnDataEntity extended, RegistryAccess registries) {
		RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);

		try {
			extended.writeAdditionalSpawnData(buffer);
			byte[] data = new byte[buffer.readableBytes()];
			buffer.readBytes(data);
			return new SpawnDataPayload(entity.getId(), data);
		} finally {
			buffer.release();
		}
	}

	public void read(Entity entity, ExtendedSpawnDataEntity extended, RegistryAccess registries) {
		RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(this.data), registries);

		try {
			extended.readAdditionalSpawnData(buffer);

			if (buffer.isReadable()) {
				throw new IllegalStateException(entity + " read " + buffer.readerIndex() + " bytes of spawn data, but the server wrote " + this.data.length);
			}
		} finally {
			buffer.release();
		}
	}

	@Override
	public Type<SpawnDataPayload> type() {
		return TYPE;
	}
}
