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
package com.digi.fqsl.content.api;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import com.digi.fqsl.attachment.api.RegistryEntryAttachment;
import com.digi.fqsl.base.impl.Fqsl;

public final class BlockContentRegistries {
	public static final RegistryEntryAttachment<Block, FlammableBlockEntry> FLAMMABLE = RegistryEntryAttachment
			.builder(BuiltInRegistries.BLOCK, Fqsl.id("flammable"), FlammableBlockEntry.CODEC)
			.build();

	public static final RegistryEntryAttachment<Block, Float> ENCHANTING_BOOSTER = RegistryEntryAttachment
			.floatRangeBuilder(BuiltInRegistries.BLOCK, Fqsl.id("enchanting_booster"), 0, 15)
			.build();

	private BlockContentRegistries() {
	}
}
