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

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import net.fabricmc.api.ClientModInitializer;

import com.digi.fqsl.clienttag.api.client.ClientTagKeys;

public final class ExampleClientTags implements ClientModInitializer {
	public static final TagKey<Block> CLIENT_ONLY = ClientTagKeys.clientOnly(tag("client_only"));
	public static final TagKey<Block> FALLBACK_ON_SERVER = ClientTagKeys.clientFallback(tag("fallback_on_server"));
	public static final TagKey<Block> FALLBACK_MISSING_ON_SERVER = ClientTagKeys.clientFallback(tag("fallback_missing_on_server"));
	public static final TagKey<Block> UNMARKED = tag("unmarked");

	private static TagKey<Block> tag(String path) {
		return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("example", path));
	}

	@Override
	public void onInitializeClient() {
	}
}
