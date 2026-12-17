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
package com.digi.fqsl.resource.test;

import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.PackResources;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public final class ResourceLoaderTests {
	private static final Identifier DIRT_TO_DIAMOND = Identifier.fromNamespaceAndPath("example", "dirt_to_diamond");

	private static boolean hasRecipe(MinecraftServer server, Identifier id) {
		return server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, id)).isPresent();
	}

	private static Item craftDirt(MinecraftServer server) {
		CraftingRecipe recipe = (CraftingRecipe) server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, DIRT_TO_DIAMOND)).orElseThrow().value();
		return recipe.assemble(CraftingInput.of(1, 1, List.of(new ItemStack(Items.DIRT)))).getItem();
	}

	private static void reload(MinecraftServer server) {
		server.reloadResources(server.getPackRepository().getSelectedIds()).join();
	}

	@GameTest
	public void defaultPacksLoad(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		helper.assertTrue(hasRecipe(server, DIRT_TO_DIAMOND), "The generated recipe should load");
		helper.assertTrue(hasRecipe(server, Identifier.fromNamespaceAndPath("example", "copied_stick")), "A pack built from the resource manager should load");
		helper.succeed();
	}

	@GameTest
	public void packsAreOrdered(GameTestHelper helper) {
		List<String> ids = helper.getLevel().getServer().getResourceManager().listPacks().map(PackResources::packId).toList();
		int generated = ids.indexOf("example:generated");
		helper.assertTrue(generated > ids.indexOf("vanilla") && generated > ids.indexOf("fabric-gametest-api-v1"), "Default packs should come after vanilla and mod packs: " + ids);
		helper.assertTrue(generated < ids.indexOf("trade_rebalance"), "Default packs should come before other packs: " + ids);
		helper.assertValueEqual(ids.getLast(), "example:overrides", "last pack");
		helper.succeed();
	}

	@GameTest
	public void changedPacksShowUpAfterReload(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		Identifier file = Identifier.fromNamespaceAndPath("example", "recipe/dirt_to_diamond.json");

		// The top pack wins over the default pack, so an override here replaces the generated recipe.
		ExamplePacks.OVERRIDES.putText(file, """
				{
					"type": "minecraft:crafting_shapeless",
					"ingredients": ["minecraft:dirt"],
					"result": {"id": "minecraft:emerald"}
				}
				""");
		reload(server);
		Item result = craftDirt(server);
		ExamplePacks.OVERRIDES.remove(file);

		ExamplePacks.GENERATED.remove(file);
		reload(server);
		boolean presentAfterRemoval = hasRecipe(server, DIRT_TO_DIAMOND);
		ExamplePacks.GENERATED.putText(file, """
				{
					"type": "minecraft:crafting_shapeless",
					"ingredients": ["minecraft:dirt"],
					"result": {"id": "minecraft:diamond"}
				}
				""");
		reload(server);

		helper.assertValueEqual(result, Items.EMERALD, "result of the overridden recipe");
		helper.assertTrue(!presentAfterRemoval, "A removed file should be gone after a reload");
		helper.assertTrue(hasRecipe(server, DIRT_TO_DIAMOND), "The recipe should be back after putting it again");
		helper.succeed();
	}
}
