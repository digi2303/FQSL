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

import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

public final class ClientAttachmentTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		Optional<Float> shine = context.computeOnClient(client -> ExampleAttachments.SHINE.get(Items.DIAMOND));

		if (!shine.equals(Optional.of(0.75F))) {
			throw new AssertionError("Expected the resource pack value 0.75 for diamond shine, got " + shine);
		}
	}
}
