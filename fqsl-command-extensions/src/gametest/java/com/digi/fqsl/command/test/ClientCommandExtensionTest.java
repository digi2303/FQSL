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
package com.digi.fqsl.command.test;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.ArgumentCommandNode;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.world.item.DyeColor;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public final class ClientCommandExtensionTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			CompletableFuture<Suggestions> suggestions = context.computeOnClient(client -> {
				ClientPacketListener connection = client.getConnection();
				List<ParsedCommandNode<SuggestionContext>> nodes = connection.commandSuggestions()
						.parse("paint lime", connection.getSuggestionsProvider())
						.parseResults()
						.getContext()
						.getNodes();

				if (!(nodes.getLast().getNode() instanceof ArgumentCommandNode<?, ?> argument) || !(SerializableArgument.unwrapOrThrow(argument.getType()) instanceof StringArgument.Word)) {
					throw new AssertionError("The client should see the color as a word, got " + nodes.getLast().getNode());
				}

				return connection.commandSuggestions().parse("paint li", connection.getSuggestionsProvider()).computeSuggestions();
			});

			context.waitFor(client -> suggestions.isDone());
			List<String> texts = suggestions.join().getList().stream().map(Suggestion::getText).toList();

			if (!texts.equals(List.of("light_blue", "light_gray", "lime"))) {
				throw new AssertionError("The server should suggest colors starting with li, got " + texts);
			}

			ExampleCommands.lastPaint = null;
			context.runOnClient(client -> client.getConnection().sendCommand("paint lime"));
			context.waitFor(client -> ExampleCommands.lastPaint == DyeColor.LIME);
		}
	}
}
