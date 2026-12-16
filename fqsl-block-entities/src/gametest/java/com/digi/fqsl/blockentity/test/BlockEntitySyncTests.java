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
package com.digi.fqsl.blockentity.test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import it.unimi.dsi.fastutil.shorts.ShortSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public final class BlockEntitySyncTests {
	private static final BlockPos POS = new BlockPos(1, 1, 1);

	private static ShortSet changedBlocks(GameTestHelper helper, BlockPos absolutePos) {
		try {
			Method getHolder = ChunkMap.class.getDeclaredMethod("getVisibleChunkIfPresent", long.class);
			getHolder.setAccessible(true);
			ChunkHolder holder = (ChunkHolder) getHolder.invoke(helper.getLevel().getChunkSource().chunkMap, ChunkPos.containing(absolutePos).pack());
			Field field = ChunkHolder.class.getDeclaredField("changedBlocksPerSection");
			field.setAccessible(true);
			ShortSet[] sections = (ShortSet[]) field.get(holder);
			ShortSet section = sections[helper.getLevel().getSectionIndex(absolutePos.getY())];
			return section != null ? section : ShortSet.of();
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}

	@GameTest
	public void syncQueuesAnUpdate(GameTestHelper helper) {
		helper.setBlock(POS, ExampleBlockEntities.COUNTER);
		CounterBlockEntity counter = helper.getBlockEntity(POS, CounterBlockEntity.class);
		BlockPos absolutePos = helper.absolutePos(POS);

		// Let the block placement itself go out first.
		helper.runAfterDelay(1, () -> {
			helper.assertTrue(!changedBlocks(helper, absolutePos).contains(SectionPos.sectionRelativePos(absolutePos)), "Nothing should be queued before syncing");

			for (int i = 0; i < 5; i++) {
				counter.increment();
			}

			// Queued positions are a set, so five syncs still send the counter once.
			helper.assertTrue(changedBlocks(helper, absolutePos).contains(SectionPos.sectionRelativePos(absolutePos)), "The counter's position should be queued");
			helper.succeed();
		});
	}

	@GameTest
	public void syncWithoutUpdatePacketFails(GameTestHelper helper) {
		helper.setBlock(POS, ExampleBlockEntities.SILENT);
		SilentBlockEntity silent = helper.getBlockEntity(POS, SilentBlockEntity.class);

		try {
			silent.sync();
		} catch (IllegalStateException e) {
			helper.assertTrue(e.getMessage().contains("getUpdatePacket"), "The error should say what to override, got: " + e.getMessage());
			helper.succeed();
			return;
		}

		helper.fail("Syncing a block entity that sends nothing should fail");
	}

	@GameTest
	public void syncOutsideALevelFails(GameTestHelper helper) {
		CounterBlockEntity counter = new CounterBlockEntity(BlockPos.ZERO, ExampleBlockEntities.COUNTER.defaultBlockState());

		try {
			counter.sync();
		} catch (IllegalStateException e) {
			helper.succeed();
			return;
		}

		helper.fail("Syncing a block entity that isn't in a level should fail");
	}
}
