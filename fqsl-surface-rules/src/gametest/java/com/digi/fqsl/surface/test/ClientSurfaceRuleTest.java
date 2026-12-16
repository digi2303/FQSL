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
package com.digi.fqsl.surface.test;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public final class ClientSurfaceRuleTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().setUseConsistentSettings(false).create()) {
			singleplayer.getServer().runOnServer(server -> {
				assertLayer(server, Level.OVERWORLD, -9, Blocks.GLASS, Blocks.STONE, Blocks.DEEPSLATE);
				assertLayer(server, Level.NETHER, 10, Blocks.GLASS, Blocks.NETHERRACK);
				assertLayer(server, Level.NETHER, 20, Blocks.TINTED_GLASS, Blocks.NETHERRACK);
				assertLayer(server, Level.END, 58, Blocks.GLASS, Blocks.END_STONE);
			});
		}
	}

	private static void assertLayer(MinecraftServer server, ResourceKey<Level> dimension, int y, Block expected, Block... replaced) {
		ChunkAccess chunk = server.getLevel(dimension).getChunk(0, 0);
		int found = 0;

		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				Block block = chunk.getBlockState(new BlockPos(x, y, z)).getBlock();

				for (Block original : replaced) {
					if (block == original) {
						throw new AssertionError("Found " + original + " at y " + y + " in " + dimension.identifier() + ", where every solid block should be " + expected);
					}
				}

				if (block == expected) {
					found++;
				}
			}
		}

		if (found == 0) {
			throw new AssertionError("No " + expected + " at y " + y + " in " + dimension.identifier());
		}
	}
}
