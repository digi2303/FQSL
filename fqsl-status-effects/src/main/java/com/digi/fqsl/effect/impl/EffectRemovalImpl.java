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
package com.digi.fqsl.effect.impl;

import java.util.Objects;
import java.util.function.Supplier;

import org.jetbrains.annotations.ApiStatus;

import com.digi.fqsl.effect.api.EffectRemovalReason;

@ApiStatus.Internal
public final class EffectRemovalImpl {
	private static final ThreadLocal<EffectRemovalReason> REASON = ThreadLocal.withInitial(() -> EffectRemovalReason.GENERIC);

	private EffectRemovalImpl() {
	}

	public static EffectRemovalReason currentReason() {
		return REASON.get();
	}

	public static <T> T withReason(EffectRemovalReason reason, Supplier<T> action) {
		Objects.requireNonNull(reason, "reason");
		EffectRemovalReason previous = REASON.get();
		REASON.set(reason);

		try {
			return action.get();
		} finally {
			REASON.set(previous);
		}
	}

	public static void setReason(EffectRemovalReason reason) {
		REASON.set(reason);
	}
}
