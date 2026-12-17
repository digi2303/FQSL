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
package com.digi.fqsl.item.test;

import java.util.Map;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;

import net.fabricmc.api.ModInitializer;

import com.digi.fqsl.item.api.CustomItemSetting;
import com.digi.fqsl.item.api.ProjectileWeaponEvents;
import com.digi.fqsl.item.api.RecipeRemainderLocation;

public final class ExampleItems implements ModInitializer {
	public static final CustomItemSetting<Integer> MAX_CHARGES = CustomItemSetting.create(0);

	public static final Item LONGBOW = register("longbow", Longbow::new, new Item.Properties().durability(384));
	public static final Item REPEATER = register("repeater", CrossbowItem::new, new Item.Properties().durability(465));
	public static final Item REUSABLE_TEMPLATE = register("reusable_template", Item::new, new Item.Properties()
			.recipeRemainder((consumed, location) -> location == RecipeRemainderLocation.SMITHING_TEMPLATE ? ItemStackTemplate.fromNonEmptyStack(consumed, 1) : null));
	public static final Item DYE_BOTTLE = register("dye_bottle", Item::new, new Item.Properties()
			.component(DataComponents.DYE, DyeColor.BLUE)
			.recipeRemainder((consumed, location) -> location == RecipeRemainderLocation.CRAFTING || location == RecipeRemainderLocation.LOOM_DYE ? new ItemStackTemplate(Items.GLASS_BOTTLE) : null));
	public static final Item WAND = register("wand", Item::new, new Item.Properties().customSetting(MAX_CHARGES, 3));
	public static final Item WHETSTONE = register("whetstone", Whetstone::new, new Item.Properties().durability(16));
	public static final Item STORM_TRIDENT = register("storm_trident", StormTrident::new, new Item.Properties()
			.durability(250)
			.attributes(TridentItem.createAttributes())
			.component(DataComponents.TOOL, TridentItem.createToolProperties())
			.enchantable(1));

	// Leaves a different vanilla item behind in each location, so tests can tell where a remainder came from.
	public static final Map<RecipeRemainderLocation, Item> PROBE_REMAINDERS = Map.of(
			RecipeRemainderLocation.CRAFTING, Items.GLASS_BOTTLE,
			RecipeRemainderLocation.FURNACE_FUEL, Items.BUCKET,
			RecipeRemainderLocation.FURNACE_INPUT, Items.STICK,
			RecipeRemainderLocation.BREWING_INGREDIENT, Items.BOWL,
			RecipeRemainderLocation.SMITHING_TEMPLATE, Items.PAPER,
			RecipeRemainderLocation.SMITHING_BASE, Items.FEATHER,
			RecipeRemainderLocation.SMITHING_ADDITION, Items.STRING,
			RecipeRemainderLocation.STONECUTTER_INPUT, Items.FLINT,
			RecipeRemainderLocation.LOOM_DYE, Items.BONE
	);
	public static final Item LOCATION_PROBE = register("location_probe", Item::new, new Item.Properties()
			.recipeRemainder((consumed, location) -> new ItemStackTemplate(PROBE_REMAINDERS.get(location))));

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("example", name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	@Override
	public void onInitialize() {
		ProjectileWeaponEvents.MODIFY_PROJECTILE.register((weapon, ammo, shooter, projectile) -> {
			if (shooter.isOnFire()) {
				projectile.igniteForSeconds(5);
			}
		});
	}
}
