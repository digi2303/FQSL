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

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

import com.digi.fqsl.datacallback.impl.DynamicEventCallbackSourceImpl;

public final class DynamicEventCallbackSource<T extends CodecAware> {
	private final DynamicEventCallbackSourceImpl<T> impl;

	private DynamicEventCallbackSource(DynamicEventCallbackSourceImpl<T> impl) {
		this.impl = impl;
	}

	// Loads listeners from data/<namespace>/<id namespace>/<id path>/ in data packs, on every load and reload.
	public static <T extends CodecAware> DynamicEventCallbackSource<T> create(Identifier id, CodecMap<T> codecs, Event<T> event, Function<Supplier<List<T>>, T> combiner) {
		DynamicEventCallbackSourceImpl<T> impl = new DynamicEventCallbackSourceImpl<>(id, codecs, event, combiner);
		ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(id, impl);
		return new DynamicEventCallbackSource<>(impl);
	}

	public void register(Identifier id, T listener) {
		this.register(id, listener, Event.DEFAULT_PHASE);
	}

	public void register(Identifier id, T listener, Identifier phase) {
		this.impl.register(id, listener, phase);
	}
}
