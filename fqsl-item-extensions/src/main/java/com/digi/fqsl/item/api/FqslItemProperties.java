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

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.world.item.Item;

import com.digi.fqsl.item.impl.CustomItemSettingsHolder;
import com.digi.fqsl.item.impl.RecipeRemaindersImpl;

public interface FqslItemProperties {
	default <T extends @Nullable Object> Item.Properties customSetting(CustomItemSetting<T> setting, @NonNull T value) {
		Objects.requireNonNull(setting, "setting");
		Objects.requireNonNull(value, "value");
		((CustomItemSettingsHolder) this).fqsl$getCustomSettings().put(setting, value);
		return (Item.Properties) this;
	}

	default Item.Properties recipeRemainder(RecipeRemainderProvider provider) {
		return this.customSetting(RecipeRemaindersImpl.PROVIDER, provider);
	}
}
