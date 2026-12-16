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

import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import com.digi.fqsl.item.api.CustomItemSetting;
import com.digi.fqsl.item.impl.CustomItemSettingsHolder;
import com.digi.fqsl.item.impl.RecipeRemaindersImpl;

@Mixin(Item.class)
abstract class ItemMixin implements CustomItemSettingsHolder {
	@Unique
	private Map<CustomItemSetting<?>, Object> customSettings = Map.of();

	@Inject(method = "<init>", at = @At("RETURN"))
	private void copyCustomSettings(Item.Properties properties, CallbackInfo ci) {
		this.customSettings = Map.copyOf(((CustomItemSettingsHolder) properties).fqsl$getCustomSettings());
	}

	@Override
	public Map<CustomItemSetting<?>, Object> fqsl$getCustomSettings() {
		return this.customSettings;
	}

	// Replaces the default from FabricItem. Items that override it themselves are left alone.
	public @Nullable ItemStackTemplate getCraftingRemainder(ItemStack stack) {
		return RecipeRemaindersImpl.getCraftingRemainder((Item) (Object) this, stack);
	}
}
