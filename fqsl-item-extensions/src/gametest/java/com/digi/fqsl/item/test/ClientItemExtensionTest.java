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

import java.lang.reflect.Method;
import java.util.List;
import java.util.stream.StreamSupport;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.renderer.entity.DrownedRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.digi.fqsl.item.impl.client.ThrownTridentAppearances;

public final class ClientItemExtensionTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {

			singleplayer.getServer().runOnServer(server -> {
				ItemStack repeater = new ItemStack(ExampleItems.REPEATER);
				repeater.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(List.of(new ItemStack(Items.ARROW))));
				server.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, repeater);
			});
			context.waitTicks(5);
			context.runOnClient(client -> {
				if (FirstPersonHandsAndItems.evaluateWhichHandsToRender(client.player) != FirstPersonHandsAndItemsRenderState.HandRenderSelection.RENDER_MAIN_HAND_ONLY) {
					throw new AssertionError("A charged modded crossbow should be held in the main hand only");
				}

				Object pose = invoke(AvatarRenderer.class, "getArmPose", new Class<?>[] {Avatar.class, ItemStack.class, InteractionHand.class}, client.player, client.player.getMainHandItem(), InteractionHand.MAIN_HAND);

				if (pose != HumanoidModel.ArmPose.CROSSBOW_HOLD) {
					throw new AssertionError("A charged modded crossbow should be held like a crossbow, got " + pose);
				}
			});

			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ExampleItems.LONGBOW));
				player.getInventory().add(new ItemStack(Items.ARROW, 16));
			});
			context.waitTicks(5);
			context.getInput().holdKey(options -> options.keyUse);
			context.waitTicks(25);
			float fov = context.computeOnClient(client -> client.player.getFieldOfViewModifier(true, 1.0F));
			context.getInput().releaseKey(options -> options.keyUse);

			if (fov > 0.9F) {
				throw new AssertionError("Drawing a modded bow should zoom in, got a field of view modifier of " + fov);
			}

			context.runOnClient(client -> {
				Skeleton skeleton = new Skeleton(EntityTypes.SKELETON, client.level);
				// Never added to the level, so it needs an id of its own before it can be rendered.
				skeleton.setId(Integer.MAX_VALUE);
				skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ExampleItems.LONGBOW));
				SkeletonRenderState state = (SkeletonRenderState) client.getEntityRenderDispatcher().getRenderer(skeleton).createRenderState(skeleton, 1.0F);

				if (!state.isHoldingBow) {
					throw new AssertionError("A skeleton holding a modded bow should be drawn holding a bow");
				}
			});

			testTridents(context, singleplayer);
		}
	}

	private static void testTridents(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		ItemStack squall = new ItemStack(ExampleItems.STORM_TRIDENT);
		squall.set(DataComponents.CUSTOM_NAME, Component.literal("Squall"));

		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			player.setItemInHand(InteractionHand.MAIN_HAND, squall.copy());
			player.setXRot(0.0F);
			ExampleItems.STORM_TRIDENT.releaseUsing(player.getMainHandItem(), player.level(), player, 0);
			player.setItemInHand(InteractionHand.MAIN_HAND, squall.copy());

			for (ThrownTrident thrown : player.level().getEntitiesOfClass(ThrownTrident.class, player.getBoundingBox().inflate(8))) {
				thrown.setNoPhysics(true);
				thrown.setNoGravity(true);
				thrown.setDeltaMovement(Vec3.ZERO);
				thrown.setPos(player.getEyePosition().add(player.getLookAngle().scale(2.5)).add(0.6, -0.3, 0));
			}
		});
		context.waitTicks(5);

		context.runOnClient(client -> {
			ThrownTrident thrown = StreamSupport.stream(client.level.entitiesForRendering().spliterator(), false)
					.filter(ThrownTrident.class::isInstance)
					.map(ThrownTrident.class::cast)
					.findFirst()
					.orElseThrow(() -> new AssertionError("The thrown storm trident never reached the client"));

			ItemStack seen = thrown.getWeaponItem();

			if (!seen.is(ExampleItems.STORM_TRIDENT) || !squall.getHoverName().equals(seen.getHoverName())) {
				throw new AssertionError("The client should know the thrown stack, got " + seen + " " + seen.getComponentsPatch());
			}

			ThrownTridentRenderState state = (ThrownTridentRenderState) client.getEntityRenderDispatcher().getRenderer(thrown).createRenderState(thrown, 1.0F);

			if (state.getData(ThrownTridentAppearances.APPEARANCE) != ExampleItemsClient.STORM_TRIDENT_APPEARANCE) {
				throw new AssertionError("A thrown storm trident should use its own appearance, got " + state.getData(ThrownTridentAppearances.APPEARANCE));
			}

			if (client.getModelManager().getItemModel(BuiltInRegistries.ITEM.getKey(ExampleItems.STORM_TRIDENT)) instanceof MissingItemModel) {
				throw new AssertionError("The storm trident's item model, which uses the fqsl:trident special model, didn't load");
			}

			Drowned drowned = new Drowned(EntityTypes.DROWNED, client.level);
			drowned.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ExampleItems.STORM_TRIDENT));
			drowned.setAggressive(true);
			Object pose = invoke(DrownedRenderer.class, client.getEntityRenderDispatcher().getRenderer(drowned), "getArmPose", new Class<?>[] {Drowned.class, HumanoidArm.class}, drowned, drowned.getMainArm());

			if (pose != HumanoidModel.ArmPose.THROW_TRIDENT) {
				throw new AssertionError("An angry drowned holding a modded trident should raise it to throw, got " + pose);
			}
		});

		context.takeScreenshot("thrown_storm_trident");
	}

	private static Object invoke(Class<?> owner, String name, Class<?>[] types, Object... args) {
		return invoke(owner, null, name, types, args);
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
}
