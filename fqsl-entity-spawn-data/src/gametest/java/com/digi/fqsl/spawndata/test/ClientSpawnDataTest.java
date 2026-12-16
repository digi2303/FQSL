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
package com.digi.fqsl.spawndata.test;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public final class ClientSpawnDataTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			int color = 0x10000 + (int) (Math.random() * 0xEF0000);

			int balloonId = singleplayer.getServer().computeOnServer(server -> {
				var player = server.getPlayerList().getPlayers().getFirst();
				Balloon balloon = ExampleSpawnData.BALLOON.create(server.overworld(), EntitySpawnReason.COMMAND);
				balloon.setColor(color);
				balloon.setCargo(new ItemStack(Items.CAKE, 3));
				balloon.setNoAi(true);
				balloon.snapTo(player.position().add(3.0, 0.0, 0.0));
				server.overworld().addFreshEntity(balloon);
				return balloon.getId();
			});

			context.waitFor(client -> client.level != null && client.level.getEntity(balloonId) instanceof Balloon balloon && balloon.colorOnFirstTick() != -1);

			context.runOnClient(client -> {
				Balloon balloon = (Balloon) client.level.getEntity(balloonId);

				if (balloon.colorOnFirstTick() != color) {
					throw new AssertionError("The balloon's color on its first client tick was " + Integer.toHexString(balloon.colorOnFirstTick()) + ", not " + Integer.toHexString(color));
				}

				if (!ItemStack.matches(balloon.cargo(), new ItemStack(Items.CAKE, 3))) {
					throw new AssertionError("The balloon's cargo on the client is " + balloon.cargo());
				}
			});
		}
	}
}
