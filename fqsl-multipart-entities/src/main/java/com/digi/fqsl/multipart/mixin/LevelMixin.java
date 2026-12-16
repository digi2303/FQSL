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

import java.util.List;
import java.util.function.Predicate;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

import com.digi.fqsl.multipart.impl.EntityPartTracker;
import com.digi.fqsl.multipart.impl.EntityParts;

@Mixin(Level.class)
abstract class LevelMixin implements EntityPartTracker {
	@Unique
	private final Int2ObjectMap<Entity> entityParts = new Int2ObjectOpenHashMap<>();

	@Override
	public Int2ObjectMap<Entity> fqsl$getEntityParts() {
		return this.entityParts;
	}

	@Inject(method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;", at = @At("RETURN"))
	private void addEntityParts(@Nullable Entity except, AABB bb, Predicate<? super Entity> selector, CallbackInfoReturnable<List<Entity>> cir) {
		for (Entity part : this.entityParts.values()) {
			if (part != except && EntityParts.owner(part) != except && selector.test(part) && bb.intersects(part.getBoundingBox())) {
				cir.getReturnValue().add(part);
			}
		}
	}

	@Inject(method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;Ljava/util/List;I)V", at = @At("RETURN"))
	private <T extends Entity> void addEntityParts(EntityTypeTest<Entity, T> type, AABB bb, Predicate<? super T> selector, List<? super T> output, int maxResults, CallbackInfo ci) {
		for (Entity part : this.entityParts.values()) {
			if (output.size() >= maxResults) {
				return;
			}

			T castPart = type.tryCast(part);

			if (castPart != null && bb.intersects(part.getBoundingBox()) && selector.test(castPart)) {
				output.add(castPart);
			}
		}
	}

	@ModifyReturnValue(method = "hasEntities", at = @At("RETURN"))
	private <T extends Entity> boolean findEntityParts(boolean hasEntities, EntityTypeTest<Entity, T> type, AABB bb, Predicate<? super T> selector) {
		if (hasEntities) {
			return true;
		}

		for (Entity part : this.entityParts.values()) {
			T castPart = type.tryCast(part);

			if (castPart != null && bb.intersects(part.getBoundingBox()) && selector.test(castPart)) {
				return true;
			}
		}

		return false;
	}
}
