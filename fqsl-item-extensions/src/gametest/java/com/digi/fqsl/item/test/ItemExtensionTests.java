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
package com.digi.fqsl.item.test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.item.api.RecipeRemainderLocation;

public final class ItemExtensionTests {
	private static ServerPlayer shooter(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
		return player;
	}

	private static List<AbstractArrow> arrows(GameTestHelper helper) {
		AABB area = new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(16);
		return helper.getLevel().getEntitiesOfClass(AbstractArrow.class, area);
	}

	private static Object invoke(Class<?> owner, Object target, String name, Class<?>[] types, Object... args) {
		try {
			Method method = owner.getDeclaredMethod(name, types);
			method.setAccessible(true);
			return method.invoke(target, args);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}

	private static boolean hasGoal(Mob mob, Class<?> goalType) {
		try {
			Field field = Mob.class.getDeclaredField("goalSelector");
			field.setAccessible(true);
			return ((GoalSelector) field.get(mob)).getAvailableGoals().stream().anyMatch(goal -> goalType.isInstance(goal.getGoal()));
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}

	private static void assertItem(GameTestHelper helper, ItemStack stack, Item expected, String what) {
		helper.assertValueEqual(stack.getItem(), expected, what);
	}

	private static void assertRemainder(GameTestHelper helper, ItemStackTemplate remainder, Item expected, String what) {
		helper.assertTrue(remainder != null && remainder.item().value() == expected, what + " should leave " + expected + ", got " + remainder);
	}

	@GameTest
	public void bowShotsRunTheEvent(GameTestHelper helper) {
		ServerPlayer player = shooter(helper);
		ItemStack longbow = new ItemStack(ExampleItems.LONGBOW);
		player.setItemInHand(InteractionHand.MAIN_HAND, longbow);
		player.igniteForSeconds(10);
		ExampleItems.LONGBOW.releaseUsing(longbow, helper.getLevel(), player, 0);

		List<AbstractArrow> arrows = arrows(helper);
		helper.assertValueEqual(arrows.size(), 1, "arrows shot");
		helper.assertTrue(arrows.getFirst().hasGlowingTag(), "The longbow should make its own arrows glow");
		helper.assertTrue(arrows.getFirst().isOnFire(), "The listener should light arrows shot by a burning player");
		helper.succeed();
	}

	@GameTest
	public void crossbowShotsRunTheEventForEachProjectile(GameTestHelper helper) {
		ServerPlayer player = shooter(helper);
		ItemStack repeater = new ItemStack(ExampleItems.REPEATER);
		repeater.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(List.of(new ItemStack(Items.ARROW), new ItemStack(Items.ARROW), new ItemStack(Items.ARROW))));
		player.setItemInHand(InteractionHand.MAIN_HAND, repeater);
		player.igniteForSeconds(10);
		((net.minecraft.world.item.CrossbowItem) ExampleItems.REPEATER).performShooting(helper.getLevel(), player, InteractionHand.MAIN_HAND, repeater, 3.15F, 1.0F, null);

		List<AbstractArrow> arrows = arrows(helper);
		helper.assertValueEqual(arrows.size(), 3, "arrows shot");
		helper.assertTrue(arrows.stream().allMatch(AbstractArrow::isOnFire), "Every arrow of a multishot should go through the event");
		helper.succeed();
	}

	@GameTest
	public void skeletonsShootModdedBows(GameTestHelper helper) {
		Skeleton skeleton = helper.spawn(EntityTypes.SKELETON, new BlockPos(1, 1, 1));
		skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ExampleItems.LONGBOW));
		Pillager target = helper.spawn(EntityTypes.PILLAGER, new BlockPos(5, 1, 1));

		helper.assertValueEqual(ProjectileUtil.getWeaponHoldingHand(skeleton, Items.BOW), InteractionHand.MAIN_HAND, "hand holding the bow");
		helper.assertTrue(hasGoal(skeleton, RangedBowAttackGoal.class), "A skeleton holding a modded bow should shoot instead of fighting up close");
		helper.assertTrue(skeleton.canUseNonMeleeWeapon(new ItemStack(ExampleItems.LONGBOW)), "Skeletons should be able to use modded bows");
		RangedBowAttackGoal<?> goal = new RangedBowAttackGoal<>(skeleton, 1.0, 20, 15.0F);
		helper.assertTrue((boolean) invoke(RangedBowAttackGoal.class, goal, "isHoldingBow", new Class<?>[0]), "The bow goal should accept a modded bow");

		skeleton.performRangedAttack(target, 1.0F);
		List<AbstractArrow> arrows = arrows(helper);
		helper.assertValueEqual(arrows.size(), 1, "arrows shot");
		helper.assertTrue(arrows.getFirst().hasGlowingTag(), "Skeleton arrows should go through the event with the skeleton's bow");
		helper.succeed();
	}

	@GameTest
	public void mobsUseModdedCrossbows(GameTestHelper helper) {
		Pillager pillager = helper.spawn(EntityTypes.PILLAGER, new BlockPos(1, 1, 1));
		pillager.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ExampleItems.REPEATER));
		helper.assertValueEqual(pillager.getArmPose(), AbstractIllager.IllagerArmPose.CROSSBOW_HOLD, "pillager arm pose");
		helper.assertTrue(pillager.canUseNonMeleeWeapon(new ItemStack(ExampleItems.REPEATER)), "Pillagers should be able to use modded crossbows");
		helper.assertTrue(hasGoal(pillager, RangedCrossbowAttackGoal.class), "pillager crossbow goal");

		RangedCrossbowAttackGoal<?> goal = new RangedCrossbowAttackGoal<>(pillager, 1.0, 8.0F);
		helper.assertTrue((boolean) invoke(RangedCrossbowAttackGoal.class, goal, "isHoldingCrossbow", new Class<?>[0]), "The crossbow goal should accept a modded crossbow");
		helper.assertValueEqual(ProjectileUtil.getWeaponHoldingHand(pillager, Items.CROSSBOW), InteractionHand.MAIN_HAND, "hand holding the crossbow");

		Piglin piglin = helper.spawn(EntityTypes.PIGLIN, new BlockPos(3, 1, 1));
		piglin.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ExampleItems.REPEATER));
		helper.assertTrue(piglin.canUseNonMeleeWeapon(new ItemStack(ExampleItems.REPEATER)), "Piglins should be able to use modded crossbows");
		helper.assertTrue((boolean) invoke(PiglinAi.class, null, "hasCrossbow", new Class<?>[] {net.minecraft.world.entity.LivingEntity.class}, piglin), "Piglin brains should see a modded crossbow");
		helper.succeed();
	}

	@GameTest
	public void customSettingsAreReadBack(GameTestHelper helper) {
		helper.assertValueEqual(ExampleItems.MAX_CHARGES.get(ExampleItems.WAND), 3, "wand charges");
		helper.assertValueEqual(ExampleItems.MAX_CHARGES.get(Items.STICK), 0, "default charges");
		helper.succeed();
	}

	@GameTest
	public void remaindersDependOnTheLocation(GameTestHelper helper) {
		ItemStack probe = new ItemStack(ExampleItems.LOCATION_PROBE);

		for (var entry : ExampleItems.PROBE_REMAINDERS.entrySet()) {
			assertRemainder(helper, entry.getKey().getRemainder(probe), entry.getValue(), entry.getKey().id().toString());
		}

		NonNullList<ItemStack> crafted = CraftingRecipe.defaultCraftingReminder(CraftingInput.of(2, 1, List.of(probe, new ItemStack(Items.MILK_BUCKET))));
		assertItem(helper, crafted.get(0), Items.GLASS_BOTTLE, "crafting remainder");
		assertItem(helper, crafted.get(1), Items.BUCKET, "vanilla crafting remainder");

		helper.assertTrue(RecipeRemainderLocation.STONECUTTER_INPUT.getRemainder(new ItemStack(Items.MILK_BUCKET)) == null, "Vanilla items shouldn't leave anything in new locations");
		helper.assertTrue(RecipeRemainderLocation.FURNACE_INPUT.getRemainder(new ItemStack(ExampleItems.DYE_BOTTLE)) == null, "Providers decide per location");
		helper.succeed();
	}

	@GameTest
	public void fabricRemaindersStillWork(GameTestHelper helper) {
		ItemStack whetstone = new ItemStack(ExampleItems.WHETSTONE);
		ItemStack crafted = CraftingRecipe.defaultCraftingReminder(CraftingInput.of(1, 1, List.of(whetstone))).getFirst();
		assertItem(helper, crafted, ExampleItems.WHETSTONE, "crafting remainder");
		helper.assertValueEqual(crafted.getDamageValue(), 1, "worn whetstone damage");
		helper.assertValueEqual(RecipeRemainderLocation.CRAFTING.getRemainder(whetstone).create().getDamageValue(), 1, "crafting location damage");
		helper.assertTrue(RecipeRemainderLocation.SMITHING_ADDITION.getRemainder(whetstone) == null, "Fabric's remainder is only for crafting, fuel and brewing");
		helper.succeed();
	}

	@GameTest
	public void fuelAndBrewingRemainders(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));

		NonNullList<ItemStack> furnaceItems = NonNullList.withSize(3, ItemStack.EMPTY);
		ItemStack fuel = new ItemStack(ExampleItems.LOCATION_PROBE);
		furnaceItems.set(1, fuel);
		invoke(AbstractFurnaceBlockEntity.class, null, "consumeFuel", new Class<?>[] {ServerLevel.class, BlockPos.class, NonNullList.class, ItemStack.class}, level, pos, furnaceItems, fuel);
		assertItem(helper, furnaceItems.get(1), Items.BUCKET, "furnace fuel remainder");

		helper.setBlock(new BlockPos(1, 1, 1), Blocks.BREWING_STAND);
		BrewingStandBlockEntity brewingStand = helper.getBlockEntity(new BlockPos(1, 1, 1), BrewingStandBlockEntity.class);
		brewingStand.setItem(3, new ItemStack(ExampleItems.LOCATION_PROBE));
		invoke(BrewingStandBlockEntity.class, null, "doBrew", new Class<?>[] {ServerLevel.class, BlockPos.class, BrewingStandBlockEntity.class}, level, pos, brewingStand);
		assertItem(helper, brewingStand.getItem(3), Items.BOWL, "brewing ingredient remainder");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void furnaceInputRemainder(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		helper.setBlock(pos, Blocks.FURNACE);
		FurnaceBlockEntity furnace = helper.getBlockEntity(pos, FurnaceBlockEntity.class);
		furnace.setItem(0, new ItemStack(ExampleItems.LOCATION_PROBE));
		furnace.setItem(1, new ItemStack(Items.COAL));

		helper.succeedWhen(() -> {
			assertItem(helper, furnace.getItem(2), Items.IRON_NUGGET, "smelting result");
			assertItem(helper, furnace.getItem(0), Items.STICK, "furnace input remainder");
		});
	}

	@GameTest
	public void smithingRemainders(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		SmithingMenu menu = new SmithingMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));
		menu.getSlot(0).set(new ItemStack(ExampleItems.REUSABLE_TEMPLATE));
		menu.getSlot(1).set(new ItemStack(ExampleItems.LOCATION_PROBE));
		menu.getSlot(2).set(new ItemStack(ExampleItems.LOCATION_PROBE));
		menu.getSlot(3).onTake(player, ItemStack.EMPTY);

		assertItem(helper, menu.getSlot(0).getItem(), ExampleItems.REUSABLE_TEMPLATE, "reusable template");
		assertItem(helper, menu.getSlot(1).getItem(), Items.FEATHER, "smithing base remainder");
		assertItem(helper, menu.getSlot(2).getItem(), Items.STRING, "smithing addition remainder");
		helper.succeed();
	}

	@GameTest
	public void stonecutterRemainders(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.getInventory().clearContent();
		StonecutterMenu menu = new StonecutterMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));
		menu.getSlot(0).set(new ItemStack(ExampleItems.LOCATION_PROBE, 2));

		menu.getSlot(1).onTake(player, ItemStack.EMPTY);
		helper.assertValueEqual(menu.getSlot(0).getItem().getCount(), 1, "probes left");
		helper.assertValueEqual(player.getInventory().countItem(Items.FLINT), 1, "remainder given to the player while the slot is in use");

		menu.getSlot(1).onTake(player, ItemStack.EMPTY);
		assertItem(helper, menu.getSlot(0).getItem(), Items.FLINT, "remainder in the emptied input slot");
		helper.succeed();
	}

	@GameTest
	public void loomRemainders(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		LoomMenu menu = new LoomMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));
		menu.getSlot(0).set(new ItemStack(Items.BANNER.white()));
		menu.getSlot(1).set(new ItemStack(ExampleItems.DYE_BOTTLE));
		menu.getSlot(3).onTake(player, ItemStack.EMPTY);

		helper.assertTrue(menu.getSlot(0).getItem().isEmpty(), "The banner should be used up");
		assertItem(helper, menu.getSlot(1).getItem(), Items.GLASS_BOTTLE, "loom dye remainder");
		helper.succeed();
	}
}
