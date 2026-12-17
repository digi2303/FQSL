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
package com.digi.fqsl.crash.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;

import com.digi.fqsl.crash.api.CrashReportEvents;

@Mixin(CrashReportUtil.class)
abstract class CrashReportUtilMixin {
	@Inject(method = "populateBlockDetails", at = @At("TAIL"))
	private static void addDetails(CrashReportCategory category, LevelHeightAccessor level, BlockPos pos, BlockState state, CallbackInfo ci) {
		CrashReportEvents.BLOCK_DETAILS.invoker().addDetails(level, pos, state, category);
	}
}
