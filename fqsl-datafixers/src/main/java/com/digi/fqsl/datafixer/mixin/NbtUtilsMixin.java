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
package com.digi.fqsl.datafixer.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.serialization.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.storage.ValueOutput;

import com.digi.fqsl.datafixer.impl.ModDataFixersImpl;

@Mixin(NbtUtils.class)
abstract class NbtUtilsMixin {
	@Inject(method = "addDataVersion(Lnet/minecraft/nbt/CompoundTag;I)Lnet/minecraft/nbt/CompoundTag;", at = @At("HEAD"))
	private static void addModDataVersions(CompoundTag tag, int version, CallbackInfoReturnable<CompoundTag> cir) {
		if (version == ModDataFixersImpl.currentVanillaVersion()) {
			ModDataFixersImpl.stamp(tag);
		}
	}

	@ModifyReturnValue(method = "addDataVersion(Lcom/mojang/serialization/Dynamic;I)Lcom/mojang/serialization/Dynamic;", at = @At("RETURN"))
	private static <T> Dynamic<T> addModDataVersions(Dynamic<T> result, Dynamic<T> tag, int version) {
		return version == ModDataFixersImpl.currentVanillaVersion() ? ModDataFixersImpl.stamp(result) : result;
	}

	@Inject(method = "addDataVersion(Lnet/minecraft/world/level/storage/ValueOutput;I)V", at = @At("HEAD"))
	private static void addModDataVersions(ValueOutput output, int version, CallbackInfo ci) {
		if (version == ModDataFixersImpl.currentVanillaVersion()) {
			ModDataFixersImpl.stamp(output);
		}
	}
}
