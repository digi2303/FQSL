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

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;

import com.digi.fqsl.datafixer.impl.ModDataFixersImpl;

@Mixin(SimpleRegionStorage.class)
abstract class SimpleRegionStorageMixin {
	@Shadow
	@Final
	private DataFixTypes dataFixType;

	@Inject(method = "upgradeChunkTag(Lnet/minecraft/nbt/CompoundTag;ILnet/minecraft/nbt/CompoundTag;I)Lnet/minecraft/nbt/CompoundTag;", at = @At("HEAD"), cancellable = true)
	private void fixCurrentChunksForMods(CompoundTag tag, int defaultVersion, @Nullable CompoundTag context, int targetVersion, CallbackInfoReturnable<CompoundTag> cir) {
		// Vanilla returns chunks at its own version untouched, before mod fixers get a chance to run.
		if (targetVersion == ModDataFixersImpl.currentVanillaVersion() && NbtUtils.getDataVersion(tag, defaultVersion) >= targetVersion && ModDataFixersImpl.isOutdated(tag)) {
			cir.setReturnValue(ModDataFixersImpl.fix(this.dataFixType.type, tag));
		}
	}
}
