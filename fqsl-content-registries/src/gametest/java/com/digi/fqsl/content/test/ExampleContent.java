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
package com.digi.fqsl.content.test;

import net.minecraft.world.level.block.Blocks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;

import com.digi.fqsl.content.api.BlockContentRegistries;
import com.digi.fqsl.content.api.FlammableBlockEntry;

public final class ExampleContent implements ModInitializer {
	@Override
	public void onInitialize() {
		BlockContentRegistries.FLAMMABLE.put(Blocks.CLAY, new FlammableBlockEntry(15, 100));
		FlammableBlockRegistry.getDefaultInstance().add(Blocks.GLASS, 30, 60);
	}
}
