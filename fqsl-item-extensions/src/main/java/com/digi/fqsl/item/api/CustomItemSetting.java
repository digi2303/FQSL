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
package com.digi.fqsl.item.api;

import java.util.Objects;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.item.Item;

import com.digi.fqsl.item.impl.CustomItemSettingsHolder;

public final class CustomItemSetting<T extends @Nullable Object> {
	private final Supplier<T> defaultValue;

	private CustomItemSetting(Supplier<T> defaultValue) {
		this.defaultValue = defaultValue;
	}

	public static <T extends @Nullable Object> CustomItemSetting<T> create(Supplier<T> defaultValue) {
		return new CustomItemSetting<>(Objects.requireNonNull(defaultValue, "defaultValue"));
	}

	public static <T extends @Nullable Object> CustomItemSetting<T> create(T defaultValue) {
		return new CustomItemSetting<>(() -> defaultValue);
	}

	@SuppressWarnings("unchecked")
	public T get(Item item) {
		Object value = ((CustomItemSettingsHolder) item).fqsl$getCustomSettings().get(this);
		return value != null ? (T) value : this.defaultValue.get();
	}
}
