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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;
import java.util.Set;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;

@ApiStatus.Internal
public final class AttachmentValues<R, V> {
	private final Map<R, V> entries = new IdentityHashMap<>();
	private final SequencedMap<TagKey<R>, V> tags = new LinkedHashMap<>();
	private final Set<R> warned = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

	public void put(R entry, V value) {
		this.entries.put(entry, value);
	}

	public void put(TagKey<R> tag, V value) {
		this.tags.remove(tag);
		this.tags.put(tag, value);
	}

	public boolean markWarned(R entry) {
		return this.warned.add(entry);
	}

	public void clear() {
		this.entries.clear();
		this.tags.clear();
	}

	public @Nullable V find(R entry, Holder<R> holder) {
		V value = this.entries.get(entry);

		if (value != null) {
			return value;
		}

		for (Map.Entry<TagKey<R>, V> tagValue : this.tags.reversed().entrySet()) {
			if (holder.is(tagValue.getKey())) {
				return tagValue.getValue();
			}
		}

		return null;
	}

	public Map<R, V> entries() {
		return Collections.unmodifiableMap(this.entries);
	}

	public SequencedMap<TagKey<R>, V> tags() {
		return Collections.unmodifiableSequencedMap(this.tags);
	}
}
