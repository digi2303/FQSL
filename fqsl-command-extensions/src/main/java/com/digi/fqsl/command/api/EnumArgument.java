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
package com.digi.fqsl.command.api;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
import net.minecraft.util.StringRepresentable;

public final class EnumArgument<E extends Enum<E>> implements ServerArgument.ContextFree<E> {
	private static final DynamicCommandExceptionType INVALID_VALUE = new DynamicCommandExceptionType(value -> Component.translatableEscape("argument.enum.invalid", value));

	private final Class<E> type;
	private final Map<String, E> values;

	private EnumArgument(Class<E> type) {
		this.type = type;
		this.values = new HashMap<>();

		for (E constant : type.getEnumConstants()) {
			String name = name(constant);

			if (!name.chars().allMatch(c -> StringReader.isAllowedInUnquotedString((char) c)) || name.isEmpty()) {
				throw new IllegalArgumentException(type.getName() + "." + constant.name() + " has the name \"" + name + "\", which can't be typed as one word in a command");
			}

			E previous = this.values.putIfAbsent(name, constant);

			if (previous != null) {
				throw new IllegalArgumentException(type.getName() + "." + previous.name() + " and " + constant.name() + " both have the name \"" + name + "\"");
			}
		}
	}

	public static <E extends Enum<E>> ArgumentType<E> enumArgument(Class<E> type) {
		return new EnumArgument<>(type).toBrigadier();
	}

	public static <E extends Enum<E>> E getEnum(CommandContext<?> context, String name, Class<E> type) {
		return context.getArgument(name, type);
	}

	private static String name(Enum<?> constant) {
		return constant instanceof StringRepresentable representable ? representable.getSerializedName() : constant.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public E parse(StringReader reader) throws CommandSyntaxException {
		int start = reader.getCursor();
		String name = reader.readUnquotedString();
		E value = this.values.get(name);

		if (value == null) {
			reader.setCursor(start);
			throw INVALID_VALUE.createWithContext(reader, name);
		}

		return value;
	}

	@Override
	public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
		return SuggestionContext.suggest(this.names(), builder);
	}

	@Override
	public Collection<String> getExamples() {
		return this.names().stream().limit(2).toList();
	}

	@Override
	public ArgumentType<?> fallback() {
		return StringArgument.word();
	}

	private List<String> names() {
		return Arrays.stream(this.type.getEnumConstants()).map(EnumArgument::name).toList();
	}

	@Override
	public String toString() {
		return "EnumArgument[" + this.type.getName() + "]";
	}
}
