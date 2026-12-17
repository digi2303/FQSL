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
package com.digi.fqsl.resource.test;

import net.minecraft.client.resources.language.I18n;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

public final class ClientResourceLoaderTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		String greeting = context.computeOnClient(client -> I18n.get("example.greeting"));

		if (!greeting.equals("Hello from memory")) {
			throw new AssertionError("The in-memory resource pack should provide translations, got " + greeting);
		}

		int startsBefore = ExamplePacksClient.starts;
		int endsBefore = ExamplePacksClient.ends;
		context.runOnClient(client -> client.reloadResourcePacks());
		context.waitFor(client -> ExamplePacksClient.ends > endsBefore, 600);

		if (ExamplePacksClient.starts != startsBefore + 1) {
			throw new AssertionError("A reload should fire the start event once");
		}

		if (ExamplePacksClient.firstReloads != 1) {
			throw new AssertionError("Only the first reload should be marked as first, got " + ExamplePacksClient.firstReloads);
		}
	}
}
