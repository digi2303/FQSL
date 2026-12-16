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
package com.digi.fqsl.multipart.test;

import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.AABB;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public final class ClientMultipartEntityTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			int snakeId = singleplayer.getServer().computeOnServer(server -> {
				var level = server.overworld();
				var player = server.getPlayerList().getPlayers().getFirst();
				Snake snake = ExampleMultipartEntities.SNAKE.spawn(level, player.blockPosition().east(3), EntitySpawnReason.COMMAND);
				snake.setNoAi(true);
				return snake.getId();
			});

			context.waitFor(client -> client.level != null && client.level.getEntity(snakeId) instanceof Snake);
			context.waitTicks(2);

			context.runOnClient(client -> {
				Snake snake = (Snake) client.level.getEntity(snakeId);

				if (snake.head().getId() != snakeId + 1 || snake.tail().getId() != snakeId + 2) {
					throw new AssertionError("Client part ids " + snake.head().getId() + " and " + snake.tail().getId() + " don't follow the snake's id " + snakeId);
				}

				List<Entity> found = client.level.getEntities((Entity) null, snake.head().getBoundingBox().inflate(0.1), entity -> true);

				if (!found.contains(snake.head())) {
					throw new AssertionError("Searching around the head on the client should find it, found " + found);
				}

				AABB cullingBox = cullingBox(client.getEntityRenderDispatcher().getRenderer(snake), snake);

				if (!cullingBox.contains(snake.head().getBoundingBox().getCenter()) || !cullingBox.contains(snake.tail().getBoundingBox().getCenter())) {
					throw new AssertionError("The snake's culling box " + cullingBox + " should cover its head and tail");
				}
			});
		}
	}

	private static AABB cullingBox(EntityRenderer<?, ?> renderer, Entity entity) {
		try {
			Method method = EntityRenderer.class.getDeclaredMethod("getBoundingBoxForCulling", Entity.class, float.class);
			method.setAccessible(true);
			return (AABB) method.invoke(renderer, entity, 1.0F);
		} catch (ReflectiveOperationException exception) {
			throw new AssertionError("Couldn't read the culling box", exception);
		}
	}
}
