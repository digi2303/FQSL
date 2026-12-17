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
package com.digi.fqsl.clienttag.test;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;

// Adds dirt to the server's copy of the tags. Client tag files are only read from the mod's own data folder, so they don't see it.
public final class ExampleServerTags implements ModInitializer {
	@Override
	public void onInitialize() {
		ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath("example", "server_tags"),
				FabricLoader.getInstance().getModContainer("fqsl-client-tags-testmod").orElseThrow(), PackActivationType.ALWAYS_ENABLED);
	}
}
