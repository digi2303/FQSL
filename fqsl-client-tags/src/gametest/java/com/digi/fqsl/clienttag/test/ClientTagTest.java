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

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.digi.fqsl.clienttag.api.client.ClientTagKeys;

public final class ClientTagTest implements FabricClientGameTest {
	private static void check(ClientGameTestContext context, Block block, TagKey<Block> tag, boolean expected) {
		boolean actual = context.computeOnClient(client -> block.defaultBlockState().is(tag));

		if (actual != expected) {
			throw new AssertionError(block + (expected ? " should" : " shouldn't") + " be in " + tag.location() + " on the client");
		}
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!ClientTagKeys.isClientOnly(ExampleClientTags.CLIENT_ONLY) || !ClientTagKeys.isClientFallback(ExampleClientTags.FALLBACK_ON_SERVER)
				|| ClientTagKeys.isClientOnly(ExampleClientTags.UNMARKED)) {
			throw new AssertionError("Tags should report how they're marked");
		}

		try {
			ClientTagKeys.clientFallback(ExampleClientTags.CLIENT_ONLY);
			throw new AssertionError("Marking a tag both ways should fail");
		} catch (IllegalArgumentException expected) {
			// Marking a tag both ways is refused.
		}

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			check(context, Blocks.DIRT, ExampleClientTags.UNMARKED, true);
			check(context, Blocks.STONE, ExampleClientTags.CLIENT_ONLY, true);
			check(context, Blocks.DIRT, ExampleClientTags.CLIENT_ONLY, false);
			check(context, Blocks.DIRT, ExampleClientTags.FALLBACK_ON_SERVER, true);
			check(context, Blocks.STONE, ExampleClientTags.FALLBACK_MISSING_ON_SERVER, true);
			check(context, Blocks.DIRT, ExampleClientTags.FALLBACK_MISSING_ON_SERVER, false);
		}
	}
}
