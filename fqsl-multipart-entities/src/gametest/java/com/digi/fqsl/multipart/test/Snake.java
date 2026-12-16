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
package com.digi.fqsl.multipart.test;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.digi.fqsl.multipart.api.EntityPart;
import com.digi.fqsl.multipart.api.MultipartEntity;

public class Snake extends PathfinderMob implements MultipartEntity {
	private final SnakePart head = new SnakePart(this, new Vec3(0.0, 0.2, 1.5), 0.6F, 2.0F);
	private final SnakePart tail = new SnakePart(this, new Vec3(0.0, 0.2, -1.5), 0.5F, 1.0F);
	private final SnakePart[] parts = {this.head, this.tail};

	public Snake(EntityType<? extends Snake> type, Level level) {
		super(type, level);
	}

	public SnakePart head() {
		return this.head;
	}

	public SnakePart tail() {
		return this.tail;
	}

	@Override
	public EntityPart<?>[] getEntityParts() {
		return this.parts;
	}

	@Override
	public void aiStep() {
		super.aiStep();

		for (SnakePart part : this.parts) {
			part.rotate(0.0F, this.yBodyRot, true);
		}
	}
}
