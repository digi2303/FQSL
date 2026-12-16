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
package com.digi.fqsl.multipart.impl;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;

import com.digi.fqsl.base.impl.Fqsl;
import com.digi.fqsl.multipart.api.EntityPart;
import com.digi.fqsl.multipart.api.MultipartEntity;

@ApiStatus.Internal
public final class EntityParts {
	private static final Logger LOGGER = Fqsl.logger("Multipart Entities");

	private EntityParts() {
	}

	public static boolean hasCustomParts(Entity entity) {
		// Vanilla already tracks the dragon's parts in its own collections.
		return entity instanceof MultipartEntity && !(entity instanceof EnderDragon);
	}

	public static Entity[] parts(Entity owner) {
		EntityPart<?>[] parts = ((MultipartEntity) owner).getEntityParts();
		Entity[] entities = new Entity[parts.length];

		for (int i = 0; i < parts.length; i++) {
			if (!(parts[i] instanceof Entity entity)) {
				throw new IllegalStateException("Part " + i + " of " + owner + " is not an Entity: " + parts[i]);
			}

			entities[i] = entity;
		}

		return entities;
	}

	public static void startTracking(Entity owner) {
		Level level = owner.level();
		Int2ObjectMap<Entity> tracked = ((EntityPartTracker) level).fqsl$getEntityParts();
		Entity[] parts = parts(owner);

		for (int i = 0; i < parts.length; i++) {
			// Clients number parts after their owner, so the server has to use the same ids.
			int id = owner.getId() + i + 1;

			if (level.isClientSide() || isFree(level, tracked, parts[i], id)) {
				parts[i].setId(id);
			} else {
				LOGGER.error("Couldn't give part {} of {} the id {} that clients expect, because another entity has it. Clients attacking this part will hit the wrong entity.", i, owner, id);
			}

			tracked.put(parts[i].getId(), parts[i]);
		}
	}

	private static boolean isFree(Level level, Int2ObjectMap<Entity> tracked, Entity part, int id) {
		return part.getId() == id || level.getEntity(id) == null && !tracked.containsKey(id);
	}

	public static void stopTracking(Entity owner) {
		Int2ObjectMap<Entity> tracked = ((EntityPartTracker) owner.level()).fqsl$getEntityParts();

		for (Entity part : parts(owner)) {
			tracked.remove(part.getId(), part);
		}
	}

	public static Entity owner(Entity part) {
		return part instanceof EntityPart<?> entityPart ? entityPart.getOwner() : part;
	}
}
