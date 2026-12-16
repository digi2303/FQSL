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
package com.digi.fqsl.recipe.api;

import java.util.function.Predicate;
import java.util.stream.Stream;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class RecipeLoadingEvents {
	public static final Event<AddRecipes> ADD = EventFactory.create(AddRecipes.class);
	public static final Event<ModifyRecipes> MODIFY = EventFactory.create(ModifyRecipes.class);
	public static final Event<RemoveRecipes> REMOVE = EventFactory.create(RemoveRecipes.class);

	private RecipeLoadingEvents() {
	}

	@FunctionalInterface
	public interface AddRecipes {
		void addRecipes(AddContext context);
	}

	@FunctionalInterface
	public interface ModifyRecipes {
		void modifyRecipes(ModifyContext context);
	}

	@FunctionalInterface
	public interface RemoveRecipes {
		void removeRecipes(RemoveContext context);
	}

	@ApiStatus.NonExtendable
	public interface RecipeView {
		HolderGetter.Provider registries();

		boolean contains(ResourceKey<Recipe<?>> key);

		@Nullable Recipe<?> get(ResourceKey<Recipe<?>> key);

		<T extends Recipe<?>> @Nullable T get(ResourceKey<Recipe<?>> key, RecipeType<T> type);

		Stream<RecipeHolder<?>> recipes();

		<T extends Recipe<?>> Stream<RecipeHolder<T>> recipes(RecipeType<T> type);
	}

	@ApiStatus.NonExtendable
	public interface AddContext extends RecipeView {
		void add(ResourceKey<Recipe<?>> key, Recipe<?> recipe);
	}

	@ApiStatus.NonExtendable
	public interface ModifyContext extends RecipeView {
		void replace(ResourceKey<Recipe<?>> key, Recipe<?> recipe);
	}

	@ApiStatus.NonExtendable
	public interface RemoveContext extends RecipeView {
		boolean remove(ResourceKey<Recipe<?>> key);

		int removeIf(Predicate<RecipeHolder<?>> predicate);

		<T extends Recipe<?>> int removeIf(RecipeType<T> type, Predicate<RecipeHolder<T>> predicate);
	}
}
