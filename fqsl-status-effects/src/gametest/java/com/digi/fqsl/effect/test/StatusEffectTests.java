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
package com.digi.fqsl.effect.test;

import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.effect.api.EffectRemoval;
import com.digi.fqsl.effect.api.EffectRemovalReason;

public final class StatusEffectTests {
	private static final BlockPos POS = new BlockPos(1, 1, 1);

	private static LivingEntity spawnWith(GameTestHelper helper, Holder<MobEffect>... effects) {
		LivingEntity pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, POS);

		for (Holder<MobEffect> effect : effects) {
			pig.addEffect(new MobEffectInstance(effect, 1200));
		}

		return pig;
	}

	private static @Nullable EffectRemovalReason reason(LivingEntity entity, Holder<MobEffect> effect) {
		return ExampleEffects.REMOVALS.getOrDefault(entity.getUUID(), Map.of()).get(effect);
	}

	private static void assertReason(GameTestHelper helper, LivingEntity entity, Holder<MobEffect> effect, EffectRemovalReason expected) {
		EffectRemovalReason actual = reason(entity, effect);
		helper.assertTrue(expected.equals(actual), "Expected reason " + expected.id() + ", got " + (actual != null ? actual.id() : "no removal"));
	}

	private static void runCommand(GameTestHelper helper, String command) {
		MinecraftServer server = helper.getLevel().getServer();
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}

	@GameTest
	public void plainRemovalIsGeneric(GameTestHelper helper) {
		LivingEntity pig = spawnWith(helper, MobEffects.SPEED);
		pig.removeEffect(MobEffects.SPEED);
		assertReason(helper, pig, MobEffects.SPEED, EffectRemovalReason.GENERIC);
		helper.succeed();
	}

	@GameTest
	public void customReason(GameTestHelper helper) {
		EffectRemovalReason magic = new EffectRemovalReason(Identifier.fromNamespaceAndPath("example", "magic"));
		LivingEntity pig = spawnWith(helper, MobEffects.SPEED, MobEffects.HASTE);

		helper.assertTrue(EffectRemoval.removeEffect(pig, MobEffects.SPEED, magic), "The effect should be removed");
		assertReason(helper, pig, MobEffects.SPEED, magic);
		helper.assertTrue(EffectRemoval.removeAllEffects(pig, magic), "The rest should be removed");
		assertReason(helper, pig, MobEffects.HASTE, magic);
		helper.assertValueEqual(EffectRemoval.currentReason(), EffectRemovalReason.GENERIC, "reason outside a removal");
		helper.succeed();
	}

	@GameTest
	public void milkCountsAsConsumedItem(GameTestHelper helper) {
		LivingEntity pig = spawnWith(helper, MobEffects.SPEED);
		Items.MILK_BUCKET.finishUsingItem(new ItemStack(Items.MILK_BUCKET), helper.getLevel(), pig);
		assertReason(helper, pig, MobEffects.SPEED, EffectRemovalReason.CONSUMED_ITEM);
		helper.succeed();
	}

	@GameTest
	public void effectCanRefuseMilk(GameTestHelper helper) {
		LivingEntity pig = spawnWith(helper, MobEffects.SPEED, ExampleEffects.STUBBORN);
		Items.MILK_BUCKET.finishUsingItem(new ItemStack(Items.MILK_BUCKET), helper.getLevel(), pig);

		helper.assertFalse(pig.hasEffect(MobEffects.SPEED), "Speed should be removed");
		helper.assertTrue(pig.hasEffect(ExampleEffects.STUBBORN), "The stubborn effect should stay");
		helper.assertTrue(reason(pig, ExampleEffects.STUBBORN) == null, "The kept effect should not be reported as removed");
		helper.assertTrue(pig.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(ExampleEffects.STUBBORN_SPEED), "The kept effect should keep its attribute modifier");

		pig.removeEffect(ExampleEffects.STUBBORN);
		helper.assertFalse(pig.hasEffect(ExampleEffects.STUBBORN), "Other reasons should still remove it");
		helper.succeed();
	}

	@GameTest
	public void totemIsUsedTotem(GameTestHelper helper) {
		LivingEntity zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, POS);
		zombie.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
		zombie.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200));
		zombie.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1000);

		helper.assertTrue(zombie.isAlive(), "The totem should save the zombie");
		assertReason(helper, zombie, MobEffects.SPEED, EffectRemovalReason.USED_TOTEM);
		helper.succeed();
	}

	@GameTest
	public void commands(GameTestHelper helper) {
		LivingEntity pig = spawnWith(helper, MobEffects.SPEED, MobEffects.HASTE);
		runCommand(helper, "effect clear " + pig.getStringUUID() + " minecraft:speed");
		assertReason(helper, pig, MobEffects.SPEED, EffectRemovalReason.COMMAND_ONE);
		runCommand(helper, "effect clear " + pig.getStringUUID());
		assertReason(helper, pig, MobEffects.HASTE, EffectRemovalReason.COMMAND_ALL);
		helper.succeed();
	}

	@GameTest
	public void expiry(GameTestHelper helper) {
		LivingEntity pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, POS);
		pig.addEffect(new MobEffectInstance(MobEffects.SPEED, 2));
		pig.addEffect(new MobEffectInstance(MobEffects.HASTE, 1200));

		helper.succeedWhen(() -> {
			assertReason(helper, pig, MobEffects.SPEED, EffectRemovalReason.EXPIRED);
			helper.assertValueEqual(EffectRemoval.currentReason(), EffectRemovalReason.GENERIC, "reason after the tick");
		});
	}
}
