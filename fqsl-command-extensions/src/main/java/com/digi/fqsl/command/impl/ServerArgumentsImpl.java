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
package com.digi.fqsl.command.impl;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.AskServer;

import com.digi.fqsl.command.api.ServerArgument;

@ApiStatus.Internal
public final class ServerArgumentsImpl {
	private ServerArgumentsImpl() {
	}

	public static void checkFallback(ServerArgument<?> argument) {
		if (!(argument.fallback() instanceof SerializableArgument.BrigadierWrapper<?> wrapper)) {
			throw new IllegalArgumentException("The fallback of " + argument + " is " + argument.fallback() + ", which isn't a vanilla argument. Use one like StringArgument.word().");
		}

		if (wrapper.argument() instanceof ServerArgument<?>) {
			throw new IllegalArgumentException("The fallback of " + argument + " is " + wrapper.argument() + ", which is a server argument too, so clients can't read it.");
		}
	}

	public static SerializableArgument<?> forClients(SerializableArgument<?> argument) {
		return argument instanceof ServerArgument<?> serverArgument ? SerializableArgument.unwrapOrThrow(serverArgument.fallback()) : argument;
	}

	public static @Nullable SuggestionProvider<?> suggestionsForClients(ArgumentCommandNode<?, ?> node, @Nullable SuggestionProvider<?> suggestions) {
		if (suggestions == null && node.getType() instanceof SerializableArgument.BrigadierWrapper<?> wrapper && wrapper.argument() instanceof ServerArgument<?>) {
			// Clients only know the fallback, so they ask the server, which suggests with the real argument.
			return AskServer.INSTANCE.toBrigadier();
		}

		return suggestions;
	}

	public static UnsupportedOperationException notSerializable(ServerArgument<?> argument) {
		return new UnsupportedOperationException(argument + " is a server argument and can't be serialized. Something wrote a command tree without replacing it with its fallback.");
	}
}
