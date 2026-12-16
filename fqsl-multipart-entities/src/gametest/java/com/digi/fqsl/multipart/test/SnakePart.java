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

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

import com.digi.fqsl.multipart.api.AbstractEntityPart;

public class SnakePart extends AbstractEntityPart<Snake> {
	private final float damageMultiplier;

	public SnakePart(Snake snake, Vec3 relativePosition, float size, float damageMultiplier) {
		super(snake, size, size);
		this.setRelativePosition(relativePosition);
		this.damageMultiplier = damageMultiplier;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return super.hurtServer(level, source, damage * this.damageMultiplier);
	}
}
