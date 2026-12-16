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

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.UpdateInterval;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.spawndata.impl.SpawnDataPayload;

public final class SpawnDataTests {
	private static final int COLOR = 0x3366CC;

	private static ItemStack namedCargo() {
		ItemStack cargo = new ItemStack(Items.CAKE, 3);
		cargo.set(DataComponents.CUSTOM_NAME, Component.literal("Party"));
		return cargo;
	}

	@GameTest
	public void spawnDataReachesTheReader(GameTestHelper helper) {
		Balloon sent = new Balloon(ExampleSpawnData.BALLOON, helper.getLevel());
		sent.setColor(COLOR);
		sent.setCargo(namedCargo());

		SpawnDataPayload payload = SpawnDataPayload.write(sent, sent, helper.getLevel().registryAccess());
		Balloon received = new Balloon(ExampleSpawnData.BALLOON, helper.getLevel());
		payload.read(received, received, helper.getLevel().registryAccess());

		helper.assertValueEqual(received.color(), COLOR, "color");
		helper.assertTrue(ItemStack.matches(received.cargo(), sent.cargo()), "The cargo, components included, should arrive unchanged");
		helper.succeed();
	}

	@GameTest
	public void unreadSpawnDataIsAnError(GameTestHelper helper) {
		Balloon sent = new Balloon(ExampleSpawnData.BALLOON, helper.getLevel());
		byte[] written = SpawnDataPayload.write(sent, sent, helper.getLevel().registryAccess()).data();
		byte[] longer = new byte[written.length + 1];
		System.arraycopy(written, 0, longer, 0, written.length);

		Balloon received = new Balloon(ExampleSpawnData.BALLOON, helper.getLevel());
		try {
			new SpawnDataPayload(sent.getId(), longer).read(received, received, helper.getLevel().registryAccess());
		} catch (IllegalStateException expected) {
			helper.succeed();
			return;
		}

		helper.fail("Reading less spawn data than the server wrote should fail");
	}

	@GameTest
	public void playersWithoutFqslGetNoSpawnData(GameTestHelper helper) {
		Balloon balloon = helper.spawn(ExampleSpawnData.BALLOON, 1, 2, 1, EntitySpawnReason.COMMAND);
		ServerEntity serverEntity = new ServerEntity(helper.getLevel(), balloon, UpdateInterval.NEVER, false, new IgnoringSynchronizer());
		List<Packet<ClientGamePacketListener>> packets = new ArrayList<>();
		serverEntity.sendPairingData(helper.makeMockServerPlayerInLevel(), packets::add);

		helper.assertFalse(packets.isEmpty(), "The balloon should still be sent");
		helper.assertTrue(packets.stream().noneMatch(packet -> (Packet<?>) packet instanceof ClientboundCustomPayloadPacket), "A player without FQSL shouldn't get spawn data, got " + packets);
		helper.succeed();
	}

	private static final class IgnoringSynchronizer implements ServerEntity.Synchronizer {
		@Override
		public void sendToTrackingPlayers(Packet<? super ClientGamePacketListener> packet) {
		}

		@Override
		public void sendToTrackingPlayersAndSelf(Packet<? super ClientGamePacketListener> packet) {
		}

		@Override
		public void sendToTrackingPlayersFiltered(Packet<? super ClientGamePacketListener> packet, Predicate<ServerPlayer> predicate) {
		}
	}
}
