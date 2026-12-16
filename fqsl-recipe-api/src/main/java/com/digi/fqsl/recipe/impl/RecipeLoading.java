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
package com.digi.fqsl.recipe.impl;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

import com.digi.fqsl.recipe.api.RecipeLoadingEvents;

@ApiStatus.Internal
public final class RecipeLoading {
	private static final Map<ResourceKey<Recipe<?>>, Function<HolderGetter.Provider, Recipe<?>>> STATIC_RECIPES = new ConcurrentHashMap<>();

	private RecipeLoading() {
	}

	public static void registerStaticRecipe(ResourceKey<Recipe<?>> key, Function<HolderGetter.Provider, Recipe<?>> factory) {
		if (STATIC_RECIPES.putIfAbsent(key, factory) != null) {
			throw new IllegalStateException("A static recipe " + key.identifier() + " is already registered");
		}
	}

	public static Map<ResourceKey<Recipe<?>>, Recipe<?>> addAndModify(Map<ResourceKey<Recipe<?>>, Recipe<?>> dataPackRecipes, HolderGetter.Provider registries) {
		Map<ResourceKey<Recipe<?>>, Recipe<?>> recipes = new HashMap<>(dataPackRecipes);
		Map<ResourceKey<Recipe<?>>, Recipe<?>> changes = new HashMap<>();
		RecipeContexts.Add add = new RecipeContexts.Add(registries, recipes, changes);

		STATIC_RECIPES.entrySet().stream()
				.sorted(Comparator.comparing(entry -> entry.getKey().identifier()))
				.forEach(entry -> add.add(entry.getKey(), entry.getValue().apply(registries)));
		RecipeLoadingEvents.ADD.invoker().addRecipes(add);
		RecipeLoadingEvents.MODIFY.invoker().modifyRecipes(new RecipeContexts.Modify(registries, recipes, changes));
		return changes;
	}

	public static HolderLookup.RegistryLookup<Recipe<?>> remove(HolderLookup.RegistryLookup<Recipe<?>> lookup, HolderLookup.Provider registries) {
		Map<ResourceKey<Recipe<?>>, Recipe<?>> recipes = lookup.listElements()
				.collect(Collectors.toMap(Holder.Reference::key, Holder.Reference::value, (first, second) -> first, LinkedHashMap::new));
		RecipeContexts.Remove remove = new RecipeContexts.Remove(registries, recipes);
		RecipeLoadingEvents.REMOVE.invoker().removeRecipes(remove);

		Set<ResourceKey<Recipe<?>>> removed = Set.copyOf(remove.removed());
		return removed.isEmpty() ? lookup : new WithoutRemoved(lookup, removed);
	}

	private record WithoutRemoved(HolderLookup.RegistryLookup<Recipe<?>> parent, Set<ResourceKey<Recipe<?>>> removed) implements HolderLookup.RegistryLookup.Delegate<Recipe<?>> {
		@Override
		public Optional<Holder.Reference<Recipe<?>>> get(ResourceKey<Recipe<?>> id) {
			return this.removed.contains(id) ? Optional.empty() : this.parent.get(id);
		}

		@Override
		public Stream<Holder.Reference<Recipe<?>>> listElements() {
			return this.parent.listElements().filter(holder -> !this.removed.contains(holder.key()));
		}
	}
}
