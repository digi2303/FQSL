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
package com.digi.fqsl.attachment.api;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;

import com.digi.fqsl.attachment.impl.AttachmentRegistry;
import com.digi.fqsl.attachment.impl.RegistryEntryAttachmentImpl;

@ApiStatus.NonExtendable
public interface RegistryEntryAttachment<R, V> {
	static <R, V> Builder<R, V> builder(Registry<R> registry, Identifier id, Codec<V> codec, StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec) {
		return new Builder<>(registry, id, codec, streamCodec);
	}

	static <R, V> Builder<R, V> builder(Registry<R> registry, Identifier id, Codec<V> codec) {
		return builder(registry, id, codec, ByteBufCodecs.fromCodecWithRegistries(codec));
	}

	static <R> Builder<R, Boolean> booleanBuilder(Registry<R> registry, Identifier id) {
		return builder(registry, id, Codec.BOOL, ByteBufCodecs.BOOL);
	}

	static <R> Builder<R, Integer> intBuilder(Registry<R> registry, Identifier id) {
		return builder(registry, id, Codec.INT, ByteBufCodecs.VAR_INT);
	}

	static <R> Builder<R, Integer> intRangeBuilder(Registry<R> registry, Identifier id, int min, int max) {
		return builder(registry, id, Codec.intRange(min, max), ByteBufCodecs.VAR_INT);
	}

	static <R> Builder<R, Float> floatBuilder(Registry<R> registry, Identifier id) {
		return builder(registry, id, Codec.FLOAT, ByteBufCodecs.FLOAT);
	}

	static <R> Builder<R, Float> floatRangeBuilder(Registry<R> registry, Identifier id, float min, float max) {
		return builder(registry, id, Codec.floatRange(min, max), ByteBufCodecs.FLOAT);
	}

	static <R> Builder<R, String> stringBuilder(Registry<R> registry, Identifier id) {
		return builder(registry, id, ExtraCodecs.NON_EMPTY_STRING, ByteBufCodecs.STRING_UTF8);
	}

	static <R, V> Optional<RegistryEntryAttachment<R, V>> get(Registry<R> registry, Identifier id) {
		return AttachmentRegistry.get(registry, id);
	}

	Registry<R> registry();

	Identifier id();

	Codec<V> codec();

	Side side();

	TagKey<R> filterTag();

	Optional<V> get(R entry);

	Stream<Entry<R, V>> entries();

	void put(R entry, V value);

	void put(TagKey<R> tag, V value);

	enum Side {
		COMMON,
		SERVER,
		CLIENT
	}

	record Entry<R, V>(R entry, V value) {
	}

	@FunctionalInterface
	interface DefaultValueProvider<R, V> {
		@Nullable V defaultValue(R entry);
	}

	final class Builder<R, V> {
		private final Registry<R> registry;
		private final Identifier id;
		private final Codec<V> codec;
		private final StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec;
		private DefaultValueProvider<R, V> defaultValue = entry -> null;
		private Predicate<? super R> validator = entry -> true;
		private Side side = Side.COMMON;

		private Builder(Registry<R> registry, Identifier id, Codec<V> codec, StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec) {
			this.registry = registry;
			this.id = id;
			this.codec = codec;
			this.streamCodec = streamCodec;
		}

		public Builder<R, V> defaultValue(V value) {
			Objects.requireNonNull(value, "value");
			return this.defaultValue(entry -> value);
		}

		public Builder<R, V> defaultValue(DefaultValueProvider<R, V> provider) {
			this.defaultValue = provider;
			return this;
		}

		public Builder<R, V> validator(Predicate<? super R> validator) {
			this.validator = Objects.requireNonNull(validator, "validator");
			return this;
		}

		public Builder<R, V> side(Side side) {
			this.side = side;
			return this;
		}

		public RegistryEntryAttachment<R, V> build() {
			RegistryEntryAttachmentImpl<R, V> attachment = new RegistryEntryAttachmentImpl<>(this.registry, this.id, this.codec, this.streamCodec, this.side, this.defaultValue, this.validator);
			AttachmentRegistry.register(attachment);
			return attachment;
		}
	}
}
