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

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;

import com.digi.fqsl.multipart.api.EntityPart;
import com.digi.fqsl.multipart.api.MultipartEntity;

@Mixin(EnderDragon.class)
abstract class EnderDragonMixin implements MultipartEntity {
	@Shadow
	public abstract EnderDragonPart[] getSubEntities();

	@Override
	public EntityPart<?>[] getEntityParts() {
		return (EntityPart<?>[]) (Object) this.getSubEntities();
	}
}
