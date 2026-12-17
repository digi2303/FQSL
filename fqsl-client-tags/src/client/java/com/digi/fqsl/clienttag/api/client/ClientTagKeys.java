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
package com.digi.fqsl.clienttag.api.client;

import net.minecraft.tags.TagKey;

import com.digi.fqsl.clienttag.impl.client.ClientTagKeysImpl;

public final class ClientTagKeys {
	private ClientTagKeys() {
	}

	// Checks of this tag on the client always use the client's own tag files, whatever the server has.
	public static <T> TagKey<T> clientOnly(TagKey<T> tag) {
		return ClientTagKeysImpl.mark(tag, ClientTagKeysImpl.Mode.CLIENT_ONLY);
	}

	// Checks of this tag on the client use the server's tag when the server has it, and the client's own tag files when it doesn't.
	public static <T> TagKey<T> clientFallback(TagKey<T> tag) {
		return ClientTagKeysImpl.mark(tag, ClientTagKeysImpl.Mode.CLIENT_FALLBACK);
	}

	public static boolean isClientOnly(TagKey<?> tag) {
		return ClientTagKeysImpl.mode(tag) == ClientTagKeysImpl.Mode.CLIENT_ONLY;
	}

	public static boolean isClientFallback(TagKey<?> tag) {
		return ClientTagKeysImpl.mode(tag) == ClientTagKeysImpl.Mode.CLIENT_FALLBACK;
	}
}
