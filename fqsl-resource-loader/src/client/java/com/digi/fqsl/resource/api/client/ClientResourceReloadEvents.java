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
package com.digi.fqsl.resource.api.client;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class ClientResourceReloadEvents {
	public static final Event<Start> START = EventFactory.createArrayBacked(Start.class, listeners -> (client, resourceManager, firstReload) -> {
		for (Start listener : listeners) {
			listener.onStart(client, resourceManager, firstReload);
		}
	});

	public static final Event<End> END = EventFactory.createArrayBacked(End.class, listeners -> (client, resourceManager, firstReload, error) -> {
		for (End listener : listeners) {
			listener.onEnd(client, resourceManager, firstReload, error);
		}
	});

	private ClientResourceReloadEvents() {
	}

	@FunctionalInterface
	public interface Start {
		void onStart(Minecraft client, ResourceManager resourceManager, boolean firstReload);
	}

	@FunctionalInterface
	public interface End {
		void onEnd(Minecraft client, ResourceManager resourceManager, boolean firstReload, @Nullable Throwable error);
	}
}
