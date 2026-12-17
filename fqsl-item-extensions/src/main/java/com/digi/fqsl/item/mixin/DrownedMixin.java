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

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.digi.fqsl.item.api.ProjectileWeaponEvents;
import com.digi.fqsl.item.impl.RangedWeapons;

@Mixin(Drowned.class)
abstract class DrownedMixin {
	@WrapOperation(method = {"performRangedAttack", "finalizeSpawn"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
	private boolean matchTridentSubclasses(ItemStack stack, Object item, Operation<Boolean> original) {
		return original.call(stack, item) || RangedWeapons.isSubclassOf(stack, item);
	}

	@WrapOperation(method = "performRangedAttack", at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/projectile/arrow/ThrownTrident;"))
	private ThrownTrident modifyThrownTrident(Level level, LivingEntity owner, ItemStack trident, Operation<ThrownTrident> original) {
		ThrownTrident thrown = original.call(level, owner, trident);
		ProjectileWeaponEvents.MODIFY_PROJECTILE.invoker().modifyProjectile(trident, trident, owner, thrown);
		return thrown;
	}
}
