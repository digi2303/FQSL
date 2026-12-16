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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestion;
import io.netty.buffer.Unpooled;
import org.jspecify.annotations.Nullable;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ServerPlayerSuggestionContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.AskServer;
import net.minecraft.commands.suggestions.CustomSuggestion;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.command.api.EnumArgument;
import com.digi.fqsl.command.api.ServerArgument;

public final class CommandExtensionTests {
	private static Output run(GameTestHelper helper, String command) {
		MinecraftServer server = helper.getLevel().getServer();
		Output output = new Output();
		CommandSourceStack source = server.createCommandSourceStack(helper.getLevel()).withSource(output);
		server.getCommands().performPrefixedCommand(source, command);
		return output;
	}

	@GameTest
	public void commandsRunWithEnumValues(GameTestHelper helper) {
		run(helper, "paint light_blue");
		helper.assertValueEqual(ExampleCommands.lastPaint, DyeColor.LIGHT_BLUE, "painted color");

		run(helper, "mood grumpy");
		helper.assertValueEqual(ExampleCommands.lastMood, ExampleCommands.Mood.GRUMPY, "mood");
		helper.succeed();
	}

	@GameTest
	public void customServerArgumentsWork(GameTestHelper helper) {
		run(helper, "level iv");
		helper.assertValueEqual(ExampleCommands.lastLevel, 4, "level");

		Output output = run(helper, "level vi");
		helper.assertTrue(output.text().contains("vi isn't a numeral from i to v"), "The argument's own error should reach the player, got " + output.text());
		helper.succeed();
	}

	@GameTest
	public void unknownValuesFailWithAMessage(GameTestHelper helper) {
		ExampleCommands.lastPaint = null;
		Output output = run(helper, "paint teal");

		helper.assertTrue(ExampleCommands.lastPaint == null, "An unknown color shouldn't run the command");
		helper.assertTrue(output.text().contains("Invalid value 'teal'"), "The error should name the bad value, got " + output.text());
		helper.succeed();
	}

	@GameTest
	public void theServerSuggestsValues(GameTestHelper helper) {
		ServerPlayerSuggestionContext context = new ServerPlayerSuggestionContext(helper.makeMockServerPlayerInLevel());
		List<String> suggestions = helper.getLevel().getServer().getCommands().suggestionBox()
				.parse("paint li", context)
				.computeSuggestions()
				.join()
				.getList()
				.stream()
				.map(Suggestion::getText)
				.toList();

		helper.assertValueEqual(suggestions, List.of("light_blue", "light_gray", "lime"), "suggestions for \"paint li\"");
		helper.succeed();
	}

	@GameTest
	public void clientsOnlyGetVanillaArguments(GameTestHelper helper) {
		ClientboundCommandsPacket packet = helper.getLevel().getServer().getCommands().suggestionBox().toPacket(helper.makeMockServerPlayerInLevel());
		FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
		ClientboundCommandsPacket.STREAM_CODEC.encode(buffer, packet);
		ClientboundCommandsPacket received = ClientboundCommandsPacket.STREAM_CODEC.decode(buffer);

		RecordingNodeBuilder nodes = new RecordingNodeBuilder();
		received.getRoot(nodes);

		helper.assertTrue(SerializableArgument.unwrapOrThrow(nodes.types.get("color")) instanceof StringArgument.Word, "Clients should see the color as a word, got " + nodes.types.get("color"));
		helper.assertTrue(nodes.suggestions.get("color") instanceof AskServer, "Clients should ask the server for color suggestions, got " + nodes.suggestions.get("color"));
		helper.succeed();
	}

	@GameTest
	public void functionsCanUseServerArguments(GameTestHelper helper) {
		helper.assertTrue(helper.getLevel().getServer().getFunctions().get(Identifier.fromNamespaceAndPath("example", "paint_red")).isPresent(), "example:paint_red should have loaded");

		ExampleCommands.lastPaint = null;
		run(helper, "function example:paint_red");
		helper.assertValueEqual(ExampleCommands.lastPaint, DyeColor.RED, "color painted by the function");
		helper.succeed();
	}

	@GameTest
	public void helpShowsTheArgument(GameTestHelper helper) {
		Output output = run(helper, "help paint");
		helper.assertTrue(output.text().contains("paint <color>"), "/help paint should show the argument, got " + output.text());
		helper.succeed();
	}

	@GameTest
	public void badArgumentsAreRejected(GameTestHelper helper) {
		try {
			EnumArgument.enumArgument(Clash.class);
			helper.fail("Two constants with the same name should be rejected");
		} catch (IllegalArgumentException expected) {
		}

		try {
			new ServerOnlyFallback().toBrigadier();
			helper.fail("A server argument that falls back to another server argument should be rejected");
		} catch (IllegalArgumentException expected) {
		}

		helper.succeed();
	}

	private enum Clash implements StringRepresentable {
		FIRST,
		SECOND;

		@Override
		public String getSerializedName() {
			return "same";
		}
	}

	private static final class ServerOnlyFallback implements ServerArgument.ContextFree<String> {
		@Override
		public String parse(StringReader reader) {
			return reader.readUnquotedString();
		}

		@Override
		public ArgumentType<?> fallback() {
			return EnumArgument.enumArgument(DyeColor.class);
		}
	}

	private static final class Output implements CommandSource {
		private final List<String> messages = new ArrayList<>();

		String text() {
			return String.join("\n", this.messages);
		}

		@Override
		public void sendSystemMessage(Component message) {
			this.messages.add(message.getString());
		}

		@Override
		public boolean acceptsSuccess() {
			return true;
		}

		@Override
		public boolean acceptsFailure() {
			return true;
		}

		@Override
		public boolean shouldInformAdmins() {
			return false;
		}
	}

	private static final class RecordingNodeBuilder implements ClientboundCommandsPacket.NodeBuilder<Object> {
		private final Map<String, ArgumentType<?>> types = new HashMap<>();
		private final Map<String, @Nullable CustomSuggestion> suggestions = new HashMap<>();

		@Override
		public ArgumentBuilder<Object, ?> createLiteral(String id) {
			return LiteralArgumentBuilder.literal(id);
		}

		@Override
		public ArgumentBuilder<Object, ?> createArgument(String id, ArgumentType<?> argumentType, @Nullable CustomSuggestion customSuggestion) {
			this.types.put(id, argumentType);
			this.suggestions.put(id, customSuggestion);
			return RequiredArgumentBuilder.argument(id, argumentType);
		}

		@Override
		public ArgumentBuilder<Object, ?> configure(ArgumentBuilder<Object, ?> builder, boolean executable, boolean restricted) {
			return builder;
		}
	}
}
