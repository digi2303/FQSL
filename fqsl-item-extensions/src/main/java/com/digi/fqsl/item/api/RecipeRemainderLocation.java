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
package com.digi.fqsl.item.api;

import org.jspecify.annotations.Nullable;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import com.digi.fqsl.item.impl.RecipeRemaindersImpl;

public record RecipeRemainderLocation(Identifier id) {
	public static final RecipeRemainderLocation CRAFTING = vanilla("crafting");
	public static final RecipeRemainderLocation FURNACE_FUEL = vanilla("furnace_fuel");
	public static final RecipeRemainderLocation FURNACE_INPUT = vanilla("furnace_input");
	public static final RecipeRemainderLocation BREWING_INGREDIENT = vanilla("brewing_ingredient");
	public static final RecipeRemainderLocation SMITHING_TEMPLATE = vanilla("smithing_template");
	public static final RecipeRemainderLocation SMITHING_BASE = vanilla("smithing_base");
	public static final RecipeRemainderLocation SMITHING_ADDITION = vanilla("smithing_addition");
	public static final RecipeRemainderLocation STONECUTTER_INPUT = vanilla("stonecutter_input");
	public static final RecipeRemainderLocation LOOM_DYE = vanilla("loom_dye");

	public @Nullable ItemStackTemplate getRemainder(ItemStack consumed) {
		return RecipeRemaindersImpl.getRemainder(consumed, this);
	}

	private static RecipeRemainderLocation vanilla(String path) {
		return new RecipeRemainderLocation(Identifier.withDefaultNamespace(path));
	}
}
