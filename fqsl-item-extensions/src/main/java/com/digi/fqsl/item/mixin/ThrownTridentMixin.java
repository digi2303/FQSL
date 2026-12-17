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
package com.digi.fqsl.item.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.digi.fqsl.spawndata.api.ExtendedSpawnDataEntity;

@Mixin(ThrownTrident.class)
abstract class ThrownTridentMixin extends AbstractArrow implements ExtendedSpawnDataEntity {
	private ThrownTridentMixin(EntityType<? extends AbstractArrow> type, Level level) {
		super(type, level);
	}

	@Override
	public void writeAdditionalSpawnData(RegistryFriendlyByteBuf buffer) {
		ItemStack.STREAM_CODEC.encode(buffer, this.getPickupItemStackOrigin());
	}

	@Override
	public void readAdditionalSpawnData(RegistryFriendlyByteBuf buffer) {
		this.setPickupItemStack(ItemStack.STREAM_CODEC.decode(buffer));
	}
}
