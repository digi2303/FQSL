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

import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;

import net.fabricmc.api.ClientModInitializer;

import com.digi.fqsl.resource.api.InMemoryPackResources;
import com.digi.fqsl.resource.api.PackRegistrationEvents;
import com.digi.fqsl.resource.api.client.ClientResourceReloadEvents;

public final class ExamplePacksClient implements ClientModInitializer {
	public static final InMemoryPackResources TRANSLATIONS = new InMemoryPackResources(
			new PackLocationInfo("example:translations", Component.literal("Translations"), PackSource.BUILT_IN, Optional.empty()),
			PackType.CLIENT_RESOURCES);
	public static int starts;
	public static int ends;
	public static int firstReloads;

	@Override
	public void onInitializeClient() {
		TRANSLATIONS.putText(Identifier.fromNamespaceAndPath("example", "lang/en_us.json"), """
				{"example.greeting": "Hello from memory"}
				""");
		PackRegistrationEvents.defaultPacks(PackType.CLIENT_RESOURCES).register(context -> context.addPack(TRANSLATIONS));

		ClientResourceReloadEvents.START.register((client, resourceManager, firstReload) -> {
			starts++;

			if (firstReload) {
				firstReloads++;
			}
		});
		ClientResourceReloadEvents.END.register((client, resourceManager, firstReload, error) -> {
			if (error == null) {
				ends++;
			}
		});
	}
}
