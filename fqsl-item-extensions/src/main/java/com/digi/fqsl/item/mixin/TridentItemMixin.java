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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.TridentItem;

import com.digi.fqsl.item.api.ProjectileWeaponEvents;

@Mixin(TridentItem.class)
abstract class TridentItemMixin {
	@ModifyArg(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/Projectile;spawnProjectileFromRotation(Lnet/minecraft/world/entity/projectile/Projectile$ProjectileFactory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;FFF)Lnet/minecraft/world/entity/projectile/Projectile;"))
	private Projectile.ProjectileFactory<?> modifyThrownTrident(Projectile.ProjectileFactory<?> factory) {
		return (level, shooter, trident) -> {
			Projectile thrown = factory.create(level, shooter, trident);
			ProjectileWeaponEvents.MODIFY_PROJECTILE.invoker().modifyProjectile(trident, trident, shooter, thrown);
			return thrown;
		};
	}
}
