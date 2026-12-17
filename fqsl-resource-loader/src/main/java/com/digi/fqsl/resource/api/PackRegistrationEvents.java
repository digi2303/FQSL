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
package com.digi.fqsl.resource.api;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

import net.fabricmc.fabric.api.event.Event;

import com.digi.fqsl.resource.impl.PackRegistrationImpl;

public final class PackRegistrationEvents {
	private PackRegistrationEvents() {
	}

	public static Event<RegisterPacks> defaultPacks(PackType type) {
		return PackRegistrationImpl.defaultPacks(type);
	}

	public static Event<RegisterPacks> topPacks(PackType type) {
		return PackRegistrationImpl.topPacks(type);
	}

	@FunctionalInterface
	public interface RegisterPacks {
		void registerPacks(Context context);
	}

	@ApiStatus.NonExtendable
	public interface Context {
		PackType packType();

		ResourceManager resourceManager();

		void addPack(PackResources pack);
	}
}
