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
package com.digi.fqsl.multipart.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import com.digi.fqsl.multipart.impl.EntityPartTracker;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
	@ModifyReturnValue(method = "getEntityOrPart", at = @At("RETURN"))
	private @Nullable Entity findEntityPart(@Nullable Entity entity, int id) {
		return entity != null ? entity : ((EntityPartTracker) this).fqsl$getEntityParts().get(id);
	}

	@WrapOperation(method = "getNextEntityId", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;hasEntityWithId(I)Z"))
	private boolean skipEntityPartIds(ServerChunkCache chunkSource, int id, Operation<Boolean> original) {
		return original.call(chunkSource, id) || ((EntityPartTracker) this).fqsl$getEntityParts().containsKey(id);
	}
}
