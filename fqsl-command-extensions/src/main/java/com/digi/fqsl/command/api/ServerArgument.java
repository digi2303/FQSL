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

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.arguments.SerializableArgument;

import com.digi.fqsl.command.impl.ServerArgumentsImpl;

public interface ServerArgument<T> extends SerializableArgument<T> {
	ArgumentType<?> fallback();

	@Override
	default SerializableArgument.Type<? extends SerializableArgument<T>> type() {
		throw ServerArgumentsImpl.notSerializable(this);
	}

	@Override
	default ArgumentType<T> toBrigadier() {
		ServerArgumentsImpl.checkFallback(this);
		return SerializableArgument.super.toBrigadier();
	}

	interface ContextFree<T> extends ServerArgument<T>, SerializableArgument.ContextFree<T> {
		@Override
		T parse(StringReader reader) throws CommandSyntaxException;

		@Override
		default SerializableArgument.Type<? extends SerializableArgument.ContextFree<T>> type() {
			throw ServerArgumentsImpl.notSerializable(this);
		}

		@Override
		default ArgumentType<T> toBrigadier() {
			ServerArgumentsImpl.checkFallback(this);
			return SerializableArgument.ContextFree.super.toBrigadier();
		}
	}
}
