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

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.multipart.api.EntityPart;
import com.digi.fqsl.multipart.api.MultipartEntity;

public final class MultipartEntityTests {
	private static final BlockPos SNAKE_POS = new BlockPos(4, 1, 4);

	@GameTest
	public void partsFollowTheOwnersIds(GameTestHelper helper) {
		Snake snake = spawnSnake(helper);

		helper.assertValueEqual(snake.head().getId(), snake.getId() + 1, "head id");
		helper.assertValueEqual(snake.tail().getId(), snake.getId() + 2, "tail id");
		helper.succeed();
	}

	@GameTest
	public void partIdsAreFixedWhenTheOwnerIsAdded(GameTestHelper helper) {
		Snake snake = new Snake(ExampleMultipartEntities.SNAKE, helper.getLevel());
		snake.head().setId(snake.getId() + 1000);
		snake.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(SNAKE_POS)));
		helper.getLevel().addFreshEntity(snake);

		helper.assertValueEqual(snake.head().getId(), snake.getId() + 1, "head id after adding the snake");
		helper.succeed();
	}

	@GameTest
	public void partsCanBeLookedUpById(GameTestHelper helper) {
		Snake snake = spawnSnake(helper);

		helper.assertValueEqual(helper.getLevel().getEntityOrPart(snake.head().getId()), snake.head(), "entity for the head id");
		helper.succeed();
	}

	@GameTest
	public void partsUnloadWithTheirOwner(GameTestHelper helper) {
		Snake snake = spawnSnake(helper);
		int headId = snake.head().getId();
		snake.discard();

		helper.assertTrue(helper.getLevel().getEntityOrPart(headId) == null, "The head id should resolve to nothing after the snake is gone");
		helper.succeed();
	}

	@GameTest
	public void areaSearchesFindParts(GameTestHelper helper) {
		Snake snake = spawnSnake(helper);

		helper.runAfterDelay(1, () -> {
			AABB aroundHead = snake.head().getBoundingBox().inflate(0.1);
			List<Entity> found = helper.getLevel().getEntities((Entity) null, aroundHead, entity -> true);

			helper.assertTrue(found.contains(snake.head()), "Searching around the head should find it, found " + found);
			helper.assertFalse(found.contains(snake.tail()), "Searching around the head should not find the tail");
			helper.assertFalse(helper.getLevel().getEntities(snake, aroundHead, entity -> true).contains(snake.head()), "Excluding the owner should exclude its parts");
			helper.succeed();
		});
	}

	@GameTest
	public void typedSearchesFindParts(GameTestHelper helper) {
		Snake snake = spawnSnake(helper);

		helper.runAfterDelay(1, () -> {
			AABB aroundSnake = snake.getBoundingBox().inflate(2.0);
			EntityTypeTest<Entity, SnakePart> parts = EntityTypeTest.forClass(SnakePart.class);
			List<SnakePart> found = helper.getLevel().getEntities(parts, aroundSnake, part -> true);

			helper.assertTrue(found.size() == 2 && found.containsAll(List.of(snake.head(), snake.tail())), "Searching for snake parts should find the head and the tail, found " + found);
			helper.assertTrue(helper.getLevel().hasEntities(parts, aroundSnake, part -> part == snake.tail()), "hasEntities should find the tail");
			helper.assertFalse(helper.getLevel().hasEntities(parts, snake.tail().getBoundingBox().move(0.0, 5.0, 0.0), part -> true), "hasEntities should not find parts outside the box");
			helper.succeed();
		});
	}

	@GameTest
	public void hurtingAPartHurtsTheOwner(GameTestHelper helper) {
		Snake snake = spawnSnake(helper);
		ServerLevel level = helper.getLevel();

		snake.head().hurtServer(level, level.damageSources().generic(), 2.0F);

		helper.assertValueEqual(snake.getHealth(), snake.getMaxHealth() - 4.0F, "health after hitting the head, which takes double damage");
		helper.succeed();
	}

	@GameTest
	public void playersCanAttackParts(GameTestHelper helper) {
		Snake snake = spawnSnake(helper);

		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
		player.attack(snake.tail());

		helper.assertTrue(snake.getHealth() < snake.getMaxHealth(), "Hitting the tail should hurt the snake");
		helper.assertTrue(player.getStats().getValue(Stats.ITEM_USED.get(Items.IRON_SWORD)) > 0, "Hitting a part should count as using the sword on the owner");
		helper.succeed();
	}

	@GameTest
	public void projectilesHitParts(GameTestHelper helper) {
		Snake snake = spawnSnake(helper);

		helper.runAfterDelay(1, () -> {
			Vec3 target = snake.tail().getBoundingBox().getCenter();
			Arrow arrow = new Arrow(helper.getLevel(), target.x - 3.0, target.y, target.z, new ItemStack(Items.ARROW), null);
			arrow.setNoGravity(true);
			arrow.shoot(1.0, 0.0, 0.0, 1.5F, 0.0F);
			helper.getLevel().addFreshEntity(arrow);
		});

		helper.succeedWhen(() -> helper.assertTrue(snake.getHealth() < snake.getMaxHealth(), "The arrow aimed at the tail should hurt the snake"));
	}

	@GameTest
	public void theEnderDragonIsMultipart(GameTestHelper helper) {
		EnderDragon dragon = new EnderDragon(EntityTypes.ENDER_DRAGON, helper.getLevel());

		helper.assertTrue(dragon instanceof MultipartEntity, "The ender dragon should be a MultipartEntity");

		for (EntityPart<?> part : ((MultipartEntity) dragon).getEntityParts()) {
			helper.assertValueEqual(part.getOwner(), dragon, "owner of a dragon part");
		}

		helper.succeed();
	}

	private static Snake spawnSnake(GameTestHelper helper) {
		Snake snake = helper.spawn(ExampleMultipartEntities.SNAKE, SNAKE_POS);
		snake.setNoAi(true);
		return snake;
	}
}
