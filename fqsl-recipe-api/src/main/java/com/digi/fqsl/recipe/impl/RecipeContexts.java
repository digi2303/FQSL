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

import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

import com.digi.fqsl.recipe.api.RecipeLoadingEvents;

final class RecipeContexts {
	private RecipeContexts() {
	}

	private abstract static class View implements RecipeLoadingEvents.RecipeView {
		private final HolderGetter.Provider registries;
		protected final Map<ResourceKey<Recipe<?>>, Recipe<?>> recipes;

		View(HolderGetter.Provider registries, Map<ResourceKey<Recipe<?>>, Recipe<?>> recipes) {
			this.registries = registries;
			this.recipes = recipes;
		}

		@Override
		public HolderGetter.Provider registries() {
			return this.registries;
		}

		@Override
		public boolean contains(ResourceKey<Recipe<?>> key) {
			return this.recipes.containsKey(key);
		}

		@Override
		public @Nullable Recipe<?> get(ResourceKey<Recipe<?>> key) {
			return this.recipes.get(key);
		}

		@Override
		@SuppressWarnings("unchecked")
		public <T extends Recipe<?>> @Nullable T get(ResourceKey<Recipe<?>> key, RecipeType<T> type) {
			Recipe<?> recipe = this.recipes.get(key);
			return recipe != null && recipe.getType() == type ? (T) recipe : null;
		}

		@Override
		public Stream<RecipeHolder<?>> recipes() {
			return this.recipes.entrySet().stream().map(entry -> new RecipeHolder<>(entry.getKey(), entry.getValue()));
		}

		@Override
		@SuppressWarnings("unchecked")
		public <T extends Recipe<?>> Stream<RecipeHolder<T>> recipes(RecipeType<T> type) {
			return this.recipes.entrySet().stream()
					.filter(entry -> entry.getValue().getType() == type)
					.map(entry -> new RecipeHolder<>(entry.getKey(), (T) entry.getValue()));
		}
	}

	static final class Add extends View implements RecipeLoadingEvents.AddContext {
		private final Set<ResourceKey<Recipe<?>>> dataPackKeys;
		private final Map<ResourceKey<Recipe<?>>, Recipe<?>> changes;

		Add(HolderGetter.Provider registries, Map<ResourceKey<Recipe<?>>, Recipe<?>> recipes, Map<ResourceKey<Recipe<?>>, Recipe<?>> changes) {
			super(registries, recipes);
			this.dataPackKeys = Set.copyOf(recipes.keySet());
			this.changes = changes;
		}

		@Override
		public void add(ResourceKey<Recipe<?>> key, Recipe<?> recipe) {
			if (this.dataPackKeys.contains(key)) {
				return;
			}

			if (this.recipes.putIfAbsent(key, recipe) != null) {
				throw new IllegalStateException("Recipe " + key.identifier() + " was already added during this load");
			}

			this.changes.put(key, recipe);
		}
	}

	static final class Modify extends View implements RecipeLoadingEvents.ModifyContext {
		private final Map<ResourceKey<Recipe<?>>, Recipe<?>> changes;

		Modify(HolderGetter.Provider registries, Map<ResourceKey<Recipe<?>>, Recipe<?>> recipes, Map<ResourceKey<Recipe<?>>, Recipe<?>> changes) {
			super(registries, recipes);
			this.changes = changes;
		}

		@Override
		public void replace(ResourceKey<Recipe<?>> key, Recipe<?> recipe) {
			if (this.recipes.replace(key, recipe) == null) {
				throw new IllegalArgumentException("Can't replace recipe " + key.identifier() + " because it doesn't exist");
			}

			this.changes.put(key, recipe);
		}
	}

	static final class Remove extends View implements RecipeLoadingEvents.RemoveContext {
		private final Set<ResourceKey<Recipe<?>>> removed = new HashSet<>();

		Remove(HolderGetter.Provider registries, Map<ResourceKey<Recipe<?>>, Recipe<?>> recipes) {
			super(registries, recipes);
		}

		Set<ResourceKey<Recipe<?>>> removed() {
			return this.removed;
		}

		@Override
		public boolean remove(ResourceKey<Recipe<?>> key) {
			if (this.recipes.remove(key) == null) {
				return false;
			}

			this.removed.add(key);
			return true;
		}

		@Override
		public int removeIf(Predicate<RecipeHolder<?>> predicate) {
			return this.removeMatching(predicate::test);
		}

		@Override
		@SuppressWarnings("unchecked")
		public <T extends Recipe<?>> int removeIf(RecipeType<T> type, Predicate<RecipeHolder<T>> predicate) {
			return this.removeMatching(holder -> holder.value().getType() == type && predicate.test((RecipeHolder<T>) holder));
		}

		private int removeMatching(Predicate<RecipeHolder<?>> predicate) {
			int count = 0;
			Iterator<Map.Entry<ResourceKey<Recipe<?>>, Recipe<?>>> iterator = this.recipes.entrySet().iterator();

			while (iterator.hasNext()) {
				Map.Entry<ResourceKey<Recipe<?>>, Recipe<?>> entry = iterator.next();

				if (predicate.test(new RecipeHolder<>(entry.getKey(), entry.getValue()))) {
					iterator.remove();
					this.removed.add(entry.getKey());
					count++;
				}
			}

			return count;
		}
	}
}
