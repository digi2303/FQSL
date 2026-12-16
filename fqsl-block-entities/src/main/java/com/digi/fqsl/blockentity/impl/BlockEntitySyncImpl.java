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
package com.digi.fqsl.blockentity.impl;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

@ApiStatus.Internal
public final class BlockEntitySyncImpl {
	// Building an update packet saves the block entity, so each type is only checked the first time it syncs.
	private static final Set<BlockEntityType<?>> SENDS_UPDATES = ConcurrentHashMap.newKeySet();

	private BlockEntitySyncImpl() {
	}

	public static void sync(BlockEntity blockEntity) {
		Level level = blockEntity.getLevel();

		if (level == null) {
			throw new IllegalStateException("Can't sync " + describe(blockEntity) + " before it's placed in a level");
		}

		if (!(level instanceof ServerLevel serverLevel)) {
			throw new IllegalStateException("Sync " + describe(blockEntity) + " on the server. Clients get their data from it");
		}

		if (!SENDS_UPDATES.contains(blockEntity.getType())) {
			if (blockEntity.getUpdatePacket() == null) {
				throw new IllegalStateException(describe(blockEntity) + " doesn't send anything to clients. Override getUpdatePacket() to return ClientboundBlockEntityDataPacket.create(this), and getUpdateTag(registries) to choose what clients get");
			}

			SENDS_UPDATES.add(blockEntity.getType());
		}

		// Vanilla sends the block and its block entity data together at the end of the tick, once per tick however often this is called.
		serverLevel.getChunkSource().blockChanged(blockEntity.getBlockPos());
	}

	private static String describe(BlockEntity blockEntity) {
		return "the " + BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()) + " block entity at " + blockEntity.getBlockPos().toShortString();
	}
}
