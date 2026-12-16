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
package com.digi.fqsl.recipe.mixin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Lifecycle;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceManagerRegistryLoadTask;
import net.minecraft.world.item.crafting.Recipe;

import com.digi.fqsl.recipe.impl.RecipeLoading;

@Mixin(ResourceManagerRegistryLoadTask.class)
abstract class ResourceManagerRegistryLoadTaskMixin<T> extends RegistryLoadTask<T> {
	@Unique
	private HolderGetter.@Nullable Provider recipeRegistries;

	private ResourceManagerRegistryLoadTaskMixin(RegistryDataLoader.RegistryData<T> data, Lifecycle lifecycle, Map<ResourceKey<?>, Exception> loadingErrors) {
		super(data, lifecycle, loadingErrors);
	}

	@Inject(method = "load", at = @At("HEAD"))
	private void captureRecipeRegistries(HolderGetter.Provider context, Executor executor, CallbackInfoReturnable<CompletableFuture<?>> cir) {
		if (this.registryKey().equals(Registries.RECIPE)) {
			this.recipeRegistries = context;
		}
	}

	@ModifyArg(method = "lambda$load$3", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceManagerRegistryLoadTask;registerElements(Ljava/util/stream/Stream;)V"))
	@SuppressWarnings("unchecked")
	private Stream<PendingRegistration<T>> applyRecipeEvents(Stream<PendingRegistration<T>> elements) {
		HolderGetter.Provider registries = this.recipeRegistries;

		if (registries == null) {
			return elements;
		}

		List<PendingRegistration<T>> pending = new ArrayList<>(elements.toList());
		Set<ResourceKey<T>> pendingKeys = new HashSet<>();
		Map<ResourceKey<Recipe<?>>, Recipe<?>> dataPackRecipes = new HashMap<>();

		for (PendingRegistration<T> registration : pending) {
			pendingKeys.add(registration.key());
			registration.value().ifLeft(recipe -> dataPackRecipes.put((ResourceKey<Recipe<?>>) (ResourceKey<?>) registration.key(), (Recipe<?>) recipe));
		}

		Map<ResourceKey<Recipe<?>>, Recipe<?>> changes = RecipeLoading.addAndModify(dataPackRecipes, registries);

		if (changes.isEmpty()) {
			return pending.stream();
		}

		pending.replaceAll(registration -> {
			Recipe<?> changed = changes.get(registration.key());
			return changed == null ? registration : new PendingRegistration<>(registration.key(), Either.left((T) changed), new RegistrationInfo(Optional.empty(), registration.registrationInfo().lifecycle()));
		});

		changes.forEach((key, recipe) -> {
			ResourceKey<T> typedKey = (ResourceKey<T>) (ResourceKey<?>) key;

			if (!pendingKeys.contains(typedKey)) {
				pending.add(new PendingRegistration<>(typedKey, Either.left((T) recipe), RegistrationInfo.BUILT_IN));
			}
		});

		pending.sort(Comparator.comparing(registration -> registration.key().identifier()));
		return pending.stream();
	}
}
