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

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;

import com.digi.fqsl.command.api.ServerArgument;

public final class RomanNumeralArgument implements ServerArgument.ContextFree<Integer> {
	private static final List<String> NUMERALS = List.of("i", "ii", "iii", "iv", "v");
	private static final DynamicCommandExceptionType NOT_A_NUMERAL = new DynamicCommandExceptionType(value -> Component.literal(value + " isn't a numeral from i to v"));

	@Override
	public Integer parse(StringReader reader) throws CommandSyntaxException {
		int start = reader.getCursor();
		String text = reader.readUnquotedString();
		int index = NUMERALS.indexOf(text);

		if (index == -1) {
			reader.setCursor(start);
			throw NOT_A_NUMERAL.createWithContext(reader, text);
		}

		return index + 1;
	}

	@Override
	public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
		return SuggestionContext.suggest(NUMERALS, builder);
	}

	@Override
	public ArgumentType<?> fallback() {
		return StringArgument.word();
	}
}
