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
package com.digi.fqsl.resource.mixin.client;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.util.Unit;

import com.digi.fqsl.resource.api.client.ClientResourceReloadEvents;

@Mixin(ReloadableResourceManager.class)
abstract class ReloadableResourceManagerMixin {
	@Unique
	private static boolean reloadedBefore;

	@Shadow
	@Final
	private PackType type;

	@WrapMethod(method = "createReload")
	private ReloadInstance fireReloadEvents(Executor backgroundExecutor, Executor mainThreadExecutor, CompletableFuture<Unit> initialTask, List<PackResources> resourcePacks, Operation<ReloadInstance> original) {
		if (this.type != PackType.CLIENT_RESOURCES) {
			return original.call(backgroundExecutor, mainThreadExecutor, initialTask, resourcePacks);
		}

		Minecraft client = Minecraft.getInstance();
		ReloadableResourceManager manager = (ReloadableResourceManager) (Object) this;
		boolean firstReload = !reloadedBefore;
		reloadedBefore = true;

		ClientResourceReloadEvents.START.invoker().onStart(client, manager, firstReload);
		ReloadInstance reload = original.call(backgroundExecutor, mainThreadExecutor, initialTask, resourcePacks);
		reload.done().whenCompleteAsync((result, error) -> {
			Throwable cause = error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
			ClientResourceReloadEvents.END.invoker().onEnd(client, manager, firstReload, cause);
		}, client);
		return reload;
	}
}
