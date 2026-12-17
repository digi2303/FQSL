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
package com.digi.fqsl.datacallback.api;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.KeyDispatchCodec;
import org.jspecify.annotations.Nullable;

import net.minecraft.resources.Identifier;

public final class CodecMap<T extends CodecAware> {
	private final Map<Identifier, MapCodec<? extends T>> codecs = new ConcurrentHashMap<>();
	private final MapCodec<T> mapCodec = new KeyDispatchCodec<>(Identifier.CODEC.fieldOf("type"), value -> DataResult.success(value.codecId()), this::lookup);
	private final Codec<T> codec = this.mapCodec.codec();

	public void register(Identifier id, MapCodec<? extends T> codec) {
		Objects.requireNonNull(codec, "codec");

		if (this.codecs.putIfAbsent(Objects.requireNonNull(id, "id"), codec) != null) {
			throw new IllegalArgumentException("A codec is already registered as " + id);
		}
	}

	public @Nullable MapCodec<? extends T> get(Identifier id) {
		return this.codecs.get(id);
	}

	// Reads and writes a value as an object with a "type" field naming its codec.
	public Codec<T> codec() {
		return this.codec;
	}

	public MapCodec<T> mapCodec() {
		return this.mapCodec;
	}

	private DataResult<MapCodec<? extends T>> lookup(Identifier id) {
		MapCodec<? extends T> codec = this.codecs.get(id);
		return codec != null ? DataResult.success(codec) : DataResult.error(() -> "Unknown type " + id);
	}
}
