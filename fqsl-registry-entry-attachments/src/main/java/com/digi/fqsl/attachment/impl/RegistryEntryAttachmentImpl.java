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
package com.digi.fqsl.attachment.impl;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import org.jetbrains.annotations.ApiStatus;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;

import com.digi.fqsl.attachment.api.RegistryEntryAttachment;

@ApiStatus.Internal
public final class RegistryEntryAttachmentImpl<R, V> implements RegistryEntryAttachment<R, V> {
	private final Registry<R> registry;
	private final Identifier id;
	private final Codec<V> codec;
	private final StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec;
	private final Side side;
	private final DefaultValueProvider<R, V> defaultValue;
	private final AttachmentValues<R, V> codeValues = new AttachmentValues<>();
	private volatile AttachmentValues<R, V> dataValues = new AttachmentValues<>();
	private final Map<R, Optional<V>> cache = Collections.synchronizedMap(new IdentityHashMap<>());

	public RegistryEntryAttachmentImpl(Registry<R> registry, Identifier id, Codec<V> codec, StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec, Side side, DefaultValueProvider<R, V> defaultValue) {
		this.registry = registry;
		this.id = id;
		this.codec = codec;
		this.streamCodec = streamCodec;
		this.side = side;
		this.defaultValue = defaultValue;
	}

	@Override
	public Registry<R> registry() {
		return this.registry;
	}

	@Override
	public Identifier id() {
		return this.id;
	}

	@Override
	public Codec<V> codec() {
		return this.codec;
	}

	public StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec() {
		return this.streamCodec;
	}

	@Override
	public Side side() {
		return this.side;
	}

	@Override
	public Optional<V> get(R entry) {
		Optional<V> cached = this.cache.get(entry);

		if (cached != null) {
			return cached;
		}

		Optional<V> value = this.explicitValue(entry).or(() -> Optional.ofNullable(this.defaultValue.defaultValue(entry)));
		this.cache.put(entry, value);
		return value;
	}

	@Override
	public Stream<Entry<R, V>> entries() {
		return this.registry.stream().flatMap(entry -> this.explicitValue(entry).map(value -> new Entry<>(entry, value)).stream());
	}

	@Override
	public void put(R entry, V value) {
		Objects.requireNonNull(value, "value");

		synchronized (this.codeValues) {
			this.codeValues.put(entry, value);
		}

		this.cache.clear();
	}

	@Override
	public void put(TagKey<R> tag, V value) {
		Objects.requireNonNull(value, "value");

		synchronized (this.codeValues) {
			this.codeValues.put(tag, value);
		}

		this.cache.clear();
	}

	public AttachmentValues<R, V> dataValues() {
		return this.dataValues;
	}

	public void setDataValues(AttachmentValues<R, V> values) {
		this.dataValues = values;
		this.cache.clear();
	}

	public void clearCache() {
		this.cache.clear();
	}

	private Optional<V> explicitValue(R entry) {
		Holder<R> holder = this.registry.wrapAsHolder(entry);
		V value = this.dataValues.find(entry, holder);

		if (value != null) {
			return Optional.of(value);
		}

		synchronized (this.codeValues) {
			return Optional.ofNullable(this.codeValues.find(entry, holder));
		}
	}

	@Override
	public String toString() {
		return "RegistryEntryAttachment[" + this.registry.key().identifier() + " / " + this.id + "]";
	}
}
