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

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;

import com.digi.fqsl.item.api.ProjectileWeaponEvents;
import com.digi.fqsl.item.impl.RangedWeapons;

@Mixin(ProjectileUtil.class)
abstract class ProjectileUtilMixin {
	// Skeletons and illusioners make their arrows here instead of going through their bow.
	@ModifyReturnValue(method = "getMobArrow", at = @At("RETURN"))
	private static AbstractArrow modifyMobArrow(AbstractArrow arrow, LivingEntity mob, ItemStack projectile, float power, @Nullable ItemStack firedFromWeapon) {
		ProjectileWeaponEvents.MODIFY_PROJECTILE.invoker().modifyProjectile(firedFromWeapon != null ? firedFromWeapon : ItemStack.EMPTY, projectile, mob, arrow);
		return arrow;
	}

	@WrapOperation(method = "getWeaponHoldingHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
	private static boolean matchWeaponSubclasses(ItemStack stack, Object item, Operation<Boolean> original) {
		return original.call(stack, item) || RangedWeapons.isSubclassOf(stack, item);
	}
}
