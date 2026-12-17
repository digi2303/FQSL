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
package com.digi.fqsl.attachment.test;

import java.util.Optional;

import io.netty.buffer.Unpooled;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.digi.fqsl.attachment.impl.AttachmentSyncPayload;

public final class ClientAttachmentTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		Optional<Float> shine = context.computeOnClient(client -> ExampleAttachments.SHINE.get(Items.DIAMOND));
		expect(shine, Optional.of(0.75F), "diamond shine from the resource pack");

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksDownload();
			context.runOnClient(client -> checkFilteredValues());

			context.runOnClient(client -> {
				RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), client.level.registryAccess());

				try {
					AttachmentSyncPayload.CODEC.encode(buf, AttachmentSyncPayload.fromDataValues());
					AttachmentSyncPayload.CODEC.decode(buf).apply();
				} finally {
					buf.release();
				}

				checkFilteredValues();
			});
		}
	}

	private static void checkFilteredValues() {
		expect(ExampleAttachments.WEIGHT.get(Blocks.DIRT), Optional.of(7), "dirt weight");
		expect(ExampleAttachments.WEIGHT.get(Blocks.GRAVEL), Optional.empty(), "weight of gravel, which the filter tag has");
		expect(ExampleAttachments.WEIGHT.get(Blocks.SPRUCE_LOG), Optional.empty(), "weight of the spruce log, which the filter tag has");
		expect(ExampleAttachments.SHINE.get(Items.DIAMOND), Optional.of(0.75F), "diamond shine in a world");
		expect(ExampleAttachments.SHINE.get(Items.EMERALD), Optional.empty(), "shine of the emerald, which the filter tag has");
	}

	private static void expect(Optional<?> actual, Optional<?> expected, String what) {
		if (!actual.equals(expected)) {
			throw new AssertionError("Expected " + expected + " for the " + what + ", got " + actual);
		}
	}
}
