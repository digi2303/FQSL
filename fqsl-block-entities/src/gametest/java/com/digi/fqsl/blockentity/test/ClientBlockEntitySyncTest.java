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

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public final class ClientBlockEntitySyncTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			BlockPos pos = singleplayer.getServer().computeOnServer(server -> {
				ServerLevel level = server.overworld();
				BlockPos counterPos = server.getPlayerList().getPlayers().getFirst().blockPosition().above(2);
				// Placing the block and changing its data in the same tick, so the data has to arrive after the block.
				level.setBlockAndUpdate(counterPos, ExampleBlockEntities.COUNTER.defaultBlockState());
				CounterBlockEntity counter = (CounterBlockEntity) level.getBlockEntity(counterPos);
				counter.increment();
				counter.increment();
				return counterPos;
			});
			context.waitTicks(5);
			assertClientCount(context, pos, 2);

			singleplayer.getServer().runOnServer(server -> ((CounterBlockEntity) server.overworld().getBlockEntity(pos)).increment());
			context.waitTicks(5);
			assertClientCount(context, pos, 3);

			context.runOnClient(client -> {
				CounterBlockEntity clientCounter = (CounterBlockEntity) client.level.getBlockEntity(pos);

				try {
					clientCounter.sync();
				} catch (IllegalStateException e) {
					return;
				}

				throw new AssertionError("Syncing on the client should fail");
			});
		}
	}

	private static void assertClientCount(ClientGameTestContext context, BlockPos pos, int expected) {
		int count = context.computeOnClient(client -> client.level.getBlockEntity(pos) instanceof CounterBlockEntity counter ? counter.getCount() : -1);

		if (count != expected) {
			throw new AssertionError("The client should see a count of " + expected + ", got " + count);
		}
	}
}
