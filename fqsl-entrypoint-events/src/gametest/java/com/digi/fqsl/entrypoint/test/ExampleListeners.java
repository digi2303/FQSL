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

import net.minecraft.server.MinecraftServer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class ExampleListeners implements ServerLifecycleEvents.ServerStarted, ServerTickEvents.EndTick {
	public static boolean started;
	public static int ticks;
	public static int earlyTicksSeenFirst;

	@Override
	public void onServerStarted(MinecraftServer server) {
		started = true;
	}

	@Override
	public void onEndTick(MinecraftServer server) {
		ticks++;

		if (EarlyTickListener.ticks == ticks) {
			earlyTicksSeenFirst++;
		}
	}
}
