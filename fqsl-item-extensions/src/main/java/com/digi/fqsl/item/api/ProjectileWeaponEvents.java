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
package com.digi.fqsl.item.api;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class ProjectileWeaponEvents {
	public static final Event<ModifyProjectile> MODIFY_PROJECTILE = EventFactory.createArrayBacked(ModifyProjectile.class, listeners -> (weapon, ammo, shooter, projectile) -> {
		// A weapon item that implements the callback hears about its own shots before anyone else.
		if (weapon.getItem() instanceof ModifyProjectile item) {
			item.modifyProjectile(weapon, ammo, shooter, projectile);
		}

		for (ModifyProjectile listener : listeners) {
			listener.modifyProjectile(weapon, ammo, shooter, projectile);
		}
	});

	private ProjectileWeaponEvents() {
	}

	@FunctionalInterface
	public interface ModifyProjectile {
		void modifyProjectile(ItemStack weapon, ItemStack ammo, LivingEntity shooter, Projectile projectile);
	}
}
