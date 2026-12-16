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
package com.digi.fqsl.recipe.test;

import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import net.fabricmc.api.ModInitializer;

import com.digi.fqsl.recipe.api.RecipeLoadingEvents;
import com.digi.fqsl.recipe.api.RecipeManagerHelper;

public final class ExampleRecipes implements ModInitializer {
	public static final ResourceKey<Recipe<?>> DIAMOND_FROM_DIRT = key("example", "diamond_from_dirt");
	public static final ResourceKey<Recipe<?>> EMERALD_FROM_STICKS = key("example", "emerald_from_sticks");
	public static final ResourceKey<Recipe<?>> FLINT_FROM_GRAVEL = key("example", "flint_from_gravel");
	public static final ResourceKey<Recipe<?>> GOLD_FROM_APPLE = key("example", "gold_from_apple");
	public static final ResourceKey<Recipe<?>> OAK_PLANKS = key("minecraft", "oak_planks");
	public static final ResourceKey<Recipe<?>> DIAMOND_BLOCK = key("minecraft", "diamond_block");
	public static final ResourceKey<Recipe<?>> CHARCOAL_FROM_DIRT = key("example", "charcoal_from_dirt");

	@Override
	public void onInitialize() {
		RecipeManagerHelper.registerStaticRecipe(DIAMOND_FROM_DIRT, registries -> shapeless(Items.DIAMOND, 1, Ingredient.of(Items.DIRT)));

		RecipeLoadingEvents.ADD.register(context -> {
			context.add(EMERALD_FROM_STICKS, shapeless(Items.EMERALD, 1, Ingredient.of(Items.STICK), Ingredient.of(Items.STICK)));
			context.add(FLINT_FROM_GRAVEL, shapeless(Items.FLINT, 1, Ingredient.of(Items.GRAVEL)));
			context.add(GOLD_FROM_APPLE, shapeless(Items.GOLD_NUGGET, 1, Ingredient.of(Items.APPLE)));
		});

		RecipeLoadingEvents.MODIFY.register(context -> {
			Ingredient oakLogs = Ingredient.of(context.registries().lookupOrThrow(Registries.ITEM).getOrThrow(ItemTags.OAK_LOGS));
			context.replace(OAK_PLANKS, shapeless(Items.OAK_PLANKS, 8, oakLogs));
			context.replace(GOLD_FROM_APPLE, shapeless(Items.GOLD_INGOT, 1, Ingredient.of(Items.APPLE)));
		});

		RecipeLoadingEvents.REMOVE.register(context -> context.remove(DIAMOND_BLOCK));
		RecipeLoadingEvents.REMOVE.register(context ->
				context.removeIf(RecipeType.SMELTING, holder -> holder.id().identifier().getNamespace().equals("example")));
	}

	private static ShapelessRecipe shapeless(Item result, int count, Ingredient... ingredients) {
		return new ShapelessRecipe(
				new Recipe.CommonInfo(true),
				new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
				new ItemStackTemplate(result, count),
				List.of(ingredients));
	}

	private static ResourceKey<Recipe<?>> key(String namespace, String path) {
		return ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(namespace, path));
	}
}
