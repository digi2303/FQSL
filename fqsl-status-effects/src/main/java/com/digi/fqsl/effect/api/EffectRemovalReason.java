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
package com.digi.fqsl.effect.api;

import java.util.Objects;

import net.minecraft.resources.Identifier;

public record EffectRemovalReason(Identifier id) {
	public static final EffectRemovalReason GENERIC = vanilla("generic");
	public static final EffectRemovalReason EXPIRED = vanilla("expired");
	public static final EffectRemovalReason CONSUMED_ITEM = vanilla("consumed_item");
	public static final EffectRemovalReason USED_TOTEM = vanilla("used_totem");
	public static final EffectRemovalReason COMMAND_ONE = vanilla("command_one");
	public static final EffectRemovalReason COMMAND_ALL = vanilla("command_all");

	public EffectRemovalReason {
		Objects.requireNonNull(id, "id");
	}

	private static EffectRemovalReason vanilla(String path) {
		return new EffectRemovalReason(Identifier.withDefaultNamespace(path));
	}
}
