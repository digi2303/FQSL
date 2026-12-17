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
package com.digi.fqsl.entrypoint.test;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;

import com.digi.fqsl.entrypoint.api.ListenerPhase;
import com.digi.fqsl.entrypoint.impl.EventListenerRegistration;

public final class EntrypointEventTests {
	private static void assertRejected(GameTestHelper helper, Object listener, String expected) {
		try {
			EventListenerRegistration.register(listener);
		} catch (IllegalArgumentException e) {
			helper.assertTrue(e.getMessage().contains(expected), "Unexpected message: " + e.getMessage());
			return;
		}

		throw helper.assertionException("The listener should be rejected");
	}

	@GameTest
	public void listenersAreRegistered(GameTestHelper helper) {
		helper.assertTrue(ExampleListeners.started, "The common listener should see the server start");
		helper.assertTrue(ExampleServerListeners.starting, "The server listener should see the server starting");
		int ticks = ExampleListeners.ticks;
		helper.succeedWhen(() -> helper.assertTrue(ExampleListeners.ticks > ticks, "The common listener should see ticks"));
	}

	@GameTest
	public void phasesAreApplied(GameTestHelper helper) {
		helper.succeedWhen(() -> {
			helper.assertTrue(ExampleListeners.ticks > 0, "Ticks should have run");
			helper.assertValueEqual(ExampleListeners.earlyTicksSeenFirst, ExampleListeners.ticks, "ticks where the early listener ran first");
		});
	}

	@GameTest
	public void ambiguousListenersAreRejected(GameTestHelper helper) {
		assertRejected(helper, (ServerConfigurationConnectionEvents.Configure) (handler, server) -> {
		}, "BEFORE_CONFIGURE");
		helper.succeed();
	}

	@GameTest
	public void listenersWithoutEventsAreRejected(GameTestHelper helper) {
		assertRejected(helper, (Runnable) () -> {
		}, "doesn't implement the listener interface of any event");
		helper.succeed();
	}

	@GameTest
	public void phasesForOtherInterfacesAreRejected(GameTestHelper helper) {
		assertRejected(helper, new WrongPhase(), "isn't one of its events");
		helper.succeed();
	}

	@ListenerPhase(listener = ServerLifecycleEvents.ServerStopped.class, phase = "example:early")
	private static final class WrongPhase implements ServerLifecycleEvents.ServerStarted {
		@Override
		public void onServerStarted(MinecraftServer server) {
		}
	}
}
