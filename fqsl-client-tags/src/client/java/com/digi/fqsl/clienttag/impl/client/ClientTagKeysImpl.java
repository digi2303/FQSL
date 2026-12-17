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
package com.digi.fqsl.clienttag.impl.client;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;

import net.fabricmc.fabric.api.tag.client.v1.ClientTags;

@ApiStatus.Internal
public final class ClientTagKeysImpl {
	// Tag keys are interned, so an identity map is enough. It's copied on write because it's read on every tag check.
	private static volatile Map<TagKey<?>, Mode> modes = Map.of();
	// Fabric's fallback check asks the holder again when the server has the tag; that inner check must get the server's answer.
	private static final ThreadLocal<Set<TagKey<?>>> RESOLVING = ThreadLocal.withInitial(HashSet::new);

	private ClientTagKeysImpl() {
	}

	public static synchronized <T> TagKey<T> mark(TagKey<T> tag, Mode mode) {
		Objects.requireNonNull(tag, "tag");
		Mode existing = modes.get(tag);

		if (existing != null && existing != mode) {
			throw new IllegalArgumentException("Tag " + tag + " is already marked " + existing);
		}

		Map<TagKey<?>, Mode> copy = new IdentityHashMap<>(modes);
		copy.put(tag, mode);
		modes = copy;
		return tag;
	}

	public static @Nullable Mode mode(TagKey<?> tag) {
		return modes.get(tag);
	}

	public static <T> boolean is(Holder.Reference<T> holder, TagKey<T> tag, boolean synced) {
		Map<TagKey<?>, Mode> current = modes;

		if (current.isEmpty()) {
			return synced;
		}

		Mode mode = current.get(tag);

		if (mode == null) {
			return synced;
		}

		return switch (mode) {
			case CLIENT_ONLY -> ClientTags.isInLocal(tag, holder.key());
			case CLIENT_FALLBACK -> fallback(holder, tag, synced);
		};
	}

	private static <T> boolean fallback(Holder.Reference<T> holder, TagKey<T> tag, boolean synced) {
		Set<TagKey<?>> resolving = RESOLVING.get();

		if (!resolving.add(tag)) {
			return synced;
		}

		try {
			return ClientTags.isInWithLocalFallback(tag, holder);
		} finally {
			resolving.remove(tag);
		}
	}

	public enum Mode {
		CLIENT_ONLY,
		CLIENT_FALLBACK
	}
}
