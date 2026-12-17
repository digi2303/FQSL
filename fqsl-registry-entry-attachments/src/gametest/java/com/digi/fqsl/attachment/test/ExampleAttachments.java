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
package com.digi.fqsl.attachment.test;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import com.digi.fqsl.attachment.api.RegistryEntryAttachment;

public final class ExampleAttachments implements ModInitializer {
	public static final Identifier MORE_FILTERS = Identifier.fromNamespaceAndPath("example", "more_filters");

	public static final RegistryEntryAttachment<Block, Integer> WEIGHT = RegistryEntryAttachment
			.intRangeBuilder(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath("example", "weight"), 0, 100)
			.defaultValue(10)
			.build();

	public static final RegistryEntryAttachment<Block, Integer> HARDNESS_LEVEL = RegistryEntryAttachment
			.intBuilder(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath("example", "hardness_level"))
			.side(RegistryEntryAttachment.Side.SERVER)
			.build();

	public static final RegistryEntryAttachment<Block, Integer> STRIP_TIME = RegistryEntryAttachment
			.intBuilder(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath("example", "strip_time"))
			.validator(block -> block.defaultBlockState().hasProperty(BlockStateProperties.AXIS))
			.defaultValue(20)
			.build();

	public static final RegistryEntryAttachment<Block, Glow> GLOW = RegistryEntryAttachment
			.builder(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath("example", "glow"), Glow.CODEC)
			.build();

	public static final RegistryEntryAttachment<GameEvent, Integer> LOUDNESS = RegistryEntryAttachment
			.intBuilder(BuiltInRegistries.GAME_EVENT, Identifier.fromNamespaceAndPath("example", "loudness"))
			.build();

	public static final RegistryEntryAttachment<Item, Float> SHINE = RegistryEntryAttachment
			.floatRangeBuilder(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath("example", "shine"), 0, 1)
			.side(RegistryEntryAttachment.Side.CLIENT)
			.build();

	@Override
	public void onInitialize() {
		WEIGHT.put(Blocks.STONE, 50);
		WEIGHT.put(Blocks.DIRT, 1);
		WEIGHT.put(Blocks.CLAY, 30);
		LOUDNESS.put(GameEvent.EAT.value(), 5);

		ModContainer testmod = FabricLoader.getInstance().getModContainer("fqsl-registry-entry-attachments-testmod").orElseThrow();
		ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath("example", "replace_values"), testmod, PackActivationType.ALWAYS_ENABLED);
		ResourceLoader.registerBuiltinPack(MORE_FILTERS, testmod, PackActivationType.NORMAL);
	}
}
