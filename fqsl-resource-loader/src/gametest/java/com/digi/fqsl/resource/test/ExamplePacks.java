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

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;

import net.fabricmc.api.ModInitializer;

import com.digi.fqsl.resource.api.InMemoryPackResources;
import com.digi.fqsl.resource.api.PackRegistrationEvents;

public final class ExamplePacks implements ModInitializer {
	public static final InMemoryPackResources GENERATED = new InMemoryPackResources(
			new PackLocationInfo("example:generated", Component.literal("Generated recipes"), PackSource.BUILT_IN, Optional.empty()),
			PackType.SERVER_DATA);
	public static final InMemoryPackResources OVERRIDES = new InMemoryPackResources(
			new PackLocationInfo("example:overrides", Component.literal("Overrides"), PackSource.BUILT_IN, Optional.empty()),
			PackType.SERVER_DATA);

	@Override
	public void onInitialize() {
		GENERATED.putText(Identifier.fromNamespaceAndPath("example", "recipe/dirt_to_diamond.json"), """
				{
					"type": "minecraft:crafting_shapeless",
					"ingredients": ["minecraft:dirt"],
					"result": {"id": "minecraft:diamond"}
				}
				""");
		PackRegistrationEvents.defaultPacks(PackType.SERVER_DATA).register(context -> context.addPack(GENERATED));

		PackRegistrationEvents.defaultPacks(PackType.SERVER_DATA).register(context -> {
			InMemoryPackResources copies = new InMemoryPackResources(
					new PackLocationInfo("example:copies", Component.literal("Copies"), PackSource.BUILT_IN, Optional.empty()),
					PackType.SERVER_DATA);

			try (InputStream input = context.resourceManager().open(Identifier.withDefaultNamespace("recipe/stick.json"))) {
				copies.putBytes(Identifier.fromNamespaceAndPath("example", "recipe/copied_stick.json"), input.readAllBytes());
			} catch (IOException e) {
				throw new RuntimeException(e);
			}

			context.addPack(copies);
		});

		PackRegistrationEvents.topPacks(PackType.SERVER_DATA).register(context -> context.addPack(OVERRIDES));
	}
}
