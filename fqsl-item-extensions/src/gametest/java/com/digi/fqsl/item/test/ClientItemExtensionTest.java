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

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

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
		}
	}

	private static Object invoke(Class<?> owner, String name, Class<?>[] types, Object... args) {
		try {
			Method method = owner.getDeclaredMethod(name, types);
			method.setAccessible(true);
			return method.invoke(null, args);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}
}
