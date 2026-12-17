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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.CrashReport;

import com.digi.fqsl.crash.api.CrashReportEvents;

@Mixin(CrashReport.class)
abstract class CrashReportMixin {
	@Unique
	private boolean detailsAdded;

	// A report is often written more than once, to the log and to a file, but its categories should only be added once.
	@Inject(method = "getDetails(Ljava/lang/StringBuilder;)V", at = @At("HEAD"))
	private void addDetails(StringBuilder builder, CallbackInfo ci) {
		if (!this.detailsAdded) {
			this.detailsAdded = true;
			CrashReportEvents.REPORT_DETAILS.invoker().addDetails((CrashReport) (Object) this);
		}
	}
}
