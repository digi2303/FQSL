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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public final class RecipeLoadingTests {
	@GameTest
	public void staticRecipeIsLoaded(GameTestHelper helper) {
		assertCrafts(helper, ExampleRecipes.DIAMOND_FROM_DIRT, new ItemStack(Items.DIAMOND), Items.DIRT);
		helper.succeed();
	}

	@GameTest
	public void addedRecipeCrafts(GameTestHelper helper) {
		assertCrafts(helper, ExampleRecipes.EMERALD_FROM_STICKS, new ItemStack(Items.EMERALD), Items.STICK, Items.STICK);
		helper.succeed();
	}

	@GameTest
	public void dataPackRecipeWinsOverAddedRecipe(GameTestHelper helper) {
		assertCrafts(helper, ExampleRecipes.FLINT_FROM_GRAVEL, new ItemStack(Items.FLINT, 3), Items.GRAVEL);
		helper.succeed();
	}

	@GameTest
	public void modifiedRecipeHasNewResult(GameTestHelper helper) {
		assertCrafts(helper, ExampleRecipes.OAK_PLANKS, new ItemStack(Items.OAK_PLANKS, 8), Items.OAK_LOG);
		helper.succeed();
	}

	@GameTest
	public void modifySeesAddedRecipes(GameTestHelper helper) {
		assertCrafts(helper, ExampleRecipes.GOLD_FROM_APPLE, new ItemStack(Items.GOLD_INGOT), Items.APPLE);
		helper.succeed();
	}

	@GameTest
	public void removedRecipeIsGone(GameTestHelper helper) {
		RecipeManager recipes = helper.getLevel().recipeAccess();
		CraftingInput nineDiamonds = CraftingInput.of(3, 3, Collections.nCopies(9, new ItemStack(Items.DIAMOND)));

		helper.assertTrue(recipes.byKey(ExampleRecipes.DIAMOND_BLOCK).isEmpty(), "The removed recipe is still in the recipe manager");
		helper.assertTrue(recipes.getRecipeFor(RecipeType.CRAFTING, nineDiamonds, helper.getLevel()).isEmpty(), "Nine diamonds still craft something");
		helper.succeed();
	}

	@GameTest
	public void removeIfRemovesMatchingRecipesOfOneType(GameTestHelper helper) {
		RecipeManager recipes = helper.getLevel().recipeAccess();

		helper.assertTrue(recipes.byKey(ExampleRecipes.CHARCOAL_FROM_DIRT).isEmpty(), "The example smelting recipe wasn't removed");
		helper.assertTrue(recipes.byKey(ExampleRecipes.EMERALD_FROM_STICKS).isPresent(), "An example crafting recipe was removed too");
		helper.succeed();
	}

	@GameTest
	public void advancementOfRemovedRecipeStillLoads(GameTestHelper helper) {
		Identifier advancement = Identifier.withDefaultNamespace("recipes/building_blocks/diamond_block");
		helper.assertTrue(helper.getLevel().getServer().getAdvancements().get(advancement) != null, "The advancement that unlocks the removed recipe didn't load");
		helper.succeed();
	}

	private static void assertCrafts(GameTestHelper helper, ResourceKey<Recipe<?>> expectedRecipe, ItemStack expectedResult, Item... ingredients) {
		List<ItemStack> stacks = Arrays.stream(ingredients).map(ItemStack::new).toList();
		CraftingInput input = CraftingInput.of(stacks.size(), 1, stacks);
		RecipeHolder<CraftingRecipe> recipe = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
				.orElseThrow(() -> helper.assertionException(Component.literal("Nothing crafts from " + stacks)));
		ItemStack result = recipe.value().assemble(input);

		helper.assertValueEqual(recipe.id(), expectedRecipe, "recipe");
		helper.assertTrue(ItemStack.matches(result, expectedResult), "Expected " + expectedResult + " but crafted " + result);
	}
}
