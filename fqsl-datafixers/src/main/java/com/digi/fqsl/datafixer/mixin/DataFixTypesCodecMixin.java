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
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.digi.fqsl.datafixer.impl.ModDataFixersImpl;

@Mixin(targets = "net.minecraft.util.datafix.DataFixTypes$1")
abstract class DataFixTypesCodecMixin {
	@ModifyReturnValue(method = "encode", at = @At("RETURN"))
	private <T> DataResult<T> addModDataVersions(DataResult<T> result, Object input, DynamicOps<T> ops, T prefix) {
		return result.map(data -> ModDataFixersImpl.stamp(new Dynamic<>(ops, data)).getValue());
	}

	@WrapOperation(method = "decode", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;decode(Lcom/mojang/serialization/Dynamic;)Lcom/mojang/serialization/DataResult;"))
	private <T> DataResult<?> removeModDataVersions(Codec<?> codec, Dynamic<T> data, Operation<DataResult<?>> original) {
		// Like DataVersion, the mod data versions aren't part of the wrapped codec's data.
		return original.call(codec, data.remove(ModDataFixersImpl.VERSIONS_KEY));
	}
}
