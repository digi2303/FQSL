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

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.util.datafix.DataFixTypes;

import com.digi.fqsl.datafixer.impl.ModDataFixersImpl;

@Mixin(DataFixTypes.class)
abstract class DataFixTypesMixin {
	@WrapMethod(method = "update(Lcom/mojang/datafixers/DataFixer;Lcom/mojang/serialization/Dynamic;II)Lcom/mojang/serialization/Dynamic;")
	private <T> Dynamic<T> runModFixers(DataFixer fixer, Dynamic<T> input, int fromVersion, int toVersion, Operation<Dynamic<T>> original) {
		Dynamic<T> fixed = original.call(fixer, input, fromVersion, toVersion);
		DataFixTypes self = (DataFixTypes) (Object) this;

		// Mod schemas are built on the current vanilla schema, so mod fixers only run once vanilla data is current.
		if (toVersion != ModDataFixersImpl.currentVanillaVersion() || self == DataFixTypes.OPTIONS) {
			return fixed;
		}

		return ModDataFixersImpl.fix(self.type, input, fixed);
	}
}
