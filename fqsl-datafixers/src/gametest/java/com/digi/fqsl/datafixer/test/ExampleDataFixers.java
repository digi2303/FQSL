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
package com.digi.fqsl.datafixer.test;

import java.util.List;
import java.util.Map;

import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.schemas.Schema;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.api.ModInitializer;

import com.digi.fqsl.datafixer.api.ModDataFixers;
import com.digi.fqsl.datafixer.api.SimpleFixes;

public final class ExampleDataFixers implements ModInitializer {
	public static final String MOD_ID = "fqsl-datafixers-testmod";
	public static final int DATA_VERSION = 1;

	public static final Identifier OLD_LAMP = Identifier.fromNamespaceAndPath("example", "glowstone_lamp");
	public static final Identifier LAMP_ID = Identifier.fromNamespaceAndPath("example", "lamp");
	public static final Identifier OLD_GEM = Identifier.fromNamespaceAndPath("example", "ruby");
	public static final Identifier GEM_ID = Identifier.fromNamespaceAndPath("example", "red_gem");
	public static final Identifier OLD_BIOME = Identifier.fromNamespaceAndPath("example", "marsh");
	public static final Identifier OLD_WISP = Identifier.fromNamespaceAndPath("example", "wisp");
	public static final Identifier WISP_ID = Identifier.fromNamespaceAndPath("example", "will_o_wisp");

	private static final ResourceKey<Block> LAMP_KEY = ResourceKey.create(Registries.BLOCK, LAMP_ID);
	public static final Block LAMP = Registry.register(BuiltInRegistries.BLOCK, LAMP_KEY, new LampBlock(BlockBehaviour.Properties.of().setId(LAMP_KEY)));
	private static final ResourceKey<Item> LAMP_ITEM_KEY = ResourceKey.create(Registries.ITEM, LAMP_ID);
	public static final Item LAMP_ITEM = Registry.register(BuiltInRegistries.ITEM, LAMP_ITEM_KEY, new BlockItem(LAMP, new Item.Properties().setId(LAMP_ITEM_KEY).useBlockDescriptionPrefix()));
	private static final ResourceKey<Item> GEM_KEY = ResourceKey.create(Registries.ITEM, GEM_ID);
	public static final Item RED_GEM = Registry.register(BuiltInRegistries.ITEM, GEM_KEY, new Item(new Item.Properties().setId(GEM_KEY)));
	private static final ResourceKey<EntityType<?>> WISP_KEY = ResourceKey.create(Registries.ENTITY_TYPE, WISP_ID);
	public static final EntityType<Marker> WILL_O_WISP = Registry.register(BuiltInRegistries.ENTITY_TYPE, WISP_KEY, EntityType.Builder.of(Marker::new, MobCategory.MISC).noLootTable().sized(0.0F, 0.0F).clientTrackingRange(0).build(WISP_KEY));

	@Override
	public void onInitialize() {
		DataFixerBuilder builder = new DataFixerBuilder(DATA_VERSION);
		ModDataFixers.createBaseSchema(builder, List.of(OLD_WISP, WISP_ID));

		Schema version1 = builder.addSchema(1, NamespacedSchema::new);
		SimpleFixes.addBlockRenameFix(builder, "Rename glowstone_lamp to lamp", Map.of(OLD_LAMP, LAMP_ID), version1);
		SimpleFixes.addBlockPropertyRenameFix(builder, "Rename the lamp's glowing property to lit", LAMP_ID, "glowing", "lit", version1);
		SimpleFixes.addItemRenameFix(builder, "Rename glowstone_lamp and ruby items", Map.of(OLD_LAMP, LAMP_ID, OLD_GEM, GEM_ID), version1);
		SimpleFixes.addBiomeRenameFix(builder, "Replace the marsh with swamps", Map.of(OLD_BIOME, Identifier.withDefaultNamespace("swamp")), version1);
		SimpleFixes.addEntityRenameFix(builder, "Rename wisp to will_o_wisp", Map.of(OLD_WISP, WISP_ID), version1);

		ModDataFixers.registerFixer(MOD_ID, DATA_VERSION, builder.build().fixer());
	}
}
