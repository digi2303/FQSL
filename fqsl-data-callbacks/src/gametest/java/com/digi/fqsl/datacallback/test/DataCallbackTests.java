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
package com.digi.fqsl.datacallback.test;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.datacallback.api.predicate.AlwaysPredicate;
import com.digi.fqsl.datacallback.api.predicate.CodecAwarePredicate;
import com.digi.fqsl.datacallback.api.predicate.NotPredicate;

public final class DataCallbackTests {
	private static List<String> run(ItemStack stack) {
		List<String> log = new ArrayList<>();
		ExampleCallbacks.MODIFY_STACK.invoker().modify(stack, log);
		return log;
	}

	@GameTest
	public void listenersRunInOrder(GameTestHelper helper) {
		helper.assertValueEqual(run(new ItemStack(Items.DIAMOND)), List.of("first", "code", "diamond", "not dirt", "data override", "late"), "log for a diamond");
		helper.assertValueEqual(run(new ItemStack(Items.DIRT)), List.of("first", "code", "data override", "late"), "log for dirt");
		helper.succeed();
	}

	@GameTest
	public void reloadingDoesNotDuplicate(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		server.reloadResources(server.getPackRepository().getSelectedIds()).join();
		helper.assertValueEqual(run(new ItemStack(Items.DIRT)), List.of("first", "code", "data override", "late"), "log after a reload");
		helper.succeed();
	}

	@GameTest
	public void predicatesRoundTrip(GameTestHelper helper) {
		CodecAwarePredicate<ItemStack> predicate = new NotPredicate<>(new AlwaysPredicate<>());
		JsonElement json = ExampleCallbacks.STACK_PREDICATES.codec().encodeStart(JsonOps.INSTANCE, predicate).getOrThrow();
		helper.assertValueEqual(json.toString(), "{\"value\":{\"type\":\"fqsl:always\"},\"type\":\"fqsl:not\"}", "encoded predicate");
		helper.assertValueEqual(ExampleCallbacks.STACK_PREDICATES.codec().parse(JsonOps.INSTANCE, json).getOrThrow(), predicate, "decoded predicate");
		helper.succeed();
	}

	@GameTest
	public void duplicateCodecsAreRejected(GameTestHelper helper) {
		try {
			ExampleCallbacks.STACK_MODIFIERS.register(Identifier.fromNamespaceAndPath("example", "log"), LogModifier.CODEC);
		} catch (IllegalArgumentException e) {
			helper.succeed();
			return;
		}

		throw helper.assertionException("Registering the same id twice should fail");
	}
}
