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
package com.digi.fqsl.content.test;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.content.api.BlockContentRegistries;

public final class ContentRegistryTests {
	private static final BlockPos FIRE = new BlockPos(3, 3, 3);
	private static final BlockPos TABLE = new BlockPos(3, 1, 3);

	@GameTest
	public void dataPackMakesBlockFlammable(GameTestHelper helper) {
		helper.assertTrue(burnsNextToFire(helper, Blocks.STONE.defaultBlockState()), "Stone should burn with a data pack flammable value");
		helper.succeed();
	}

	@GameTest
	public void codeValueMakesBlockFlammable(GameTestHelper helper) {
		helper.assertTrue(burnsNextToFire(helper, Blocks.CLAY.defaultBlockState()), "Clay should burn with a code flammable value");
		helper.succeed();
	}

	@GameTest
	public void dataPackBeatsFabricFlammableRegistry(GameTestHelper helper) {
		helper.assertFalse(burnsNextToFire(helper, Blocks.GLASS.defaultBlockState()), "Glass should not burn: the data pack sets its odds to 0");
		helper.succeed();
	}

	@GameTest
	public void filterTagIgnoresFlammableValue(GameTestHelper helper) {
		helper.assertValueEqual(BlockContentRegistries.FLAMMABLE.get(Blocks.COBBLESTONE), Optional.empty(), "cobblestone flammable value");
		helper.assertFalse(burnsNextToFire(helper, Blocks.COBBLESTONE.defaultBlockState()), "Cobblestone should not burn: it's in #fqsl:filter/flammable");
		helper.succeed();
	}

	@GameTest
	public void vanillaFlammabilityIsKept(GameTestHelper helper) {
		helper.assertTrue(burnsNextToFire(helper, Blocks.OAK_PLANKS.defaultBlockState()), "Oak planks should still burn");
		helper.assertFalse(burnsNextToFire(helper, Blocks.DIRT.defaultBlockState()), "Dirt should still not burn");
		helper.assertFalse(burnsNextToFire(helper, Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.WATERLOGGED, true)), "Waterlogged stairs should not burn");
		helper.succeed();
	}

	@GameTest
	public void dataPackSetsSculkFrequency(GameTestHelper helper) {
		helper.assertValueEqual(VibrationSystem.getGameEventFrequency(GameEvent.EAT.key()), 3, "eat frequency");
		helper.assertValueEqual(VibrationSystem.getGameEventFrequency(GameEvent.STEP.key()), 1, "step frequency");
		helper.succeed();
	}

	@GameTest
	public void boostedBlocksCountAsSeveralBookshelves(GameTestHelper helper) {
		helper.assertValueEqual(topEnchantingCost(helper, Blocks.DIAMOND_BLOCK), 30, "top cost with two boosted blocks");
		helper.succeed();
	}

	@GameTest
	public void plainBookshelvesCountAsOne(GameTestHelper helper) {
		int cost = topEnchantingCost(helper, Blocks.BOOKSHELF);
		helper.assertTrue(cost < 30, "Two bookshelves gave the maximum cost " + cost);
		helper.succeed();
	}

	private static boolean burnsNextToFire(GameTestHelper helper, BlockState neighbor) {
		helper.setBlock(FIRE.north(), neighbor);
		return BaseFireBlock.getState(helper.getLevel(), helper.absolutePos(FIRE)).getValue(FireBlock.NORTH);
	}

	private static int topEnchantingCost(GameTestHelper helper, Block shelf) {
		helper.setBlock(TABLE, Blocks.ENCHANTING_TABLE);
		helper.setBlock(TABLE.west(2), shelf);
		helper.setBlock(TABLE.east(2), shelf);

		EnchantmentMenu menu = new EnchantmentMenu(0, helper.makeMockServerPlayerInLevel().getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(TABLE)));
		menu.getSlot(0).set(new ItemStack(Items.DIAMOND_SWORD));
		return menu.costs[2];
	}
}
