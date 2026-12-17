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
package com.digi.fqsl.crash.impl;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.SystemReport;

// A listener that throws while a crash report is being written must not hide the original crash, so its error goes into the report.
@ApiStatus.Internal
public final class CrashReportListeners {
	private CrashReportListeners() {
	}

	public static void run(Object listener, Runnable action, CrashReportCategory category) {
		try {
			action.run();
		} catch (Throwable t) {
			category.setDetailError(failure(listener), t);
		}
	}

	public static void run(Object listener, Runnable action, SystemReport report) {
		try {
			action.run();
		} catch (Throwable t) {
			report.setDetail(failure(listener), t.toString());
		}
	}

	public static void run(Object listener, Runnable action, CrashReport report) {
		try {
			action.run();
		} catch (Throwable t) {
			report.addCategory("Crash report listener").setDetailError(failure(listener), t);
		}
	}

	private static String failure(Object listener) {
		return "Failed listener " + listener.getClass().getName();
	}
}
