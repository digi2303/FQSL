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
package com.digi.fqsl.crash.test;

import net.minecraft.world.level.block.Blocks;

import net.fabricmc.api.ModInitializer;

import com.digi.fqsl.crash.api.CrashReportEvents;

public final class ExampleCrashDetails implements ModInitializer {
	@Override
	public void onInitialize() {
		CrashReportEvents.SYSTEM_DETAILS.register(report -> report.setDetail("Example Mod Mode", "testing"));
		CrashReportEvents.REPORT_DETAILS.register(report -> report.addCategory("Example Mod").setDetail("Loaded widgets", 3));
		CrashReportEvents.LEVEL_DETAILS.register((level, category) -> category.setDetail("Example Level Data", level.dimension().identifier()));
		CrashReportEvents.ENTITY_DETAILS.register((entity, category) -> category.setDetail("Example Entity Data", entity.tickCount));
		CrashReportEvents.BLOCK_ENTITY_DETAILS.register((blockEntity, category) -> category.setDetail("Example Block Entity Data", blockEntity.getType().builtInRegistryHolder().getRegisteredName()));
		CrashReportEvents.BLOCK_DETAILS.register((level, pos, state, category) -> {
			if (state.is(Blocks.BEDROCK)) {
				throw new IllegalStateException("Bedrock details are broken");
			}
		});
		CrashReportEvents.BLOCK_DETAILS.register((level, pos, state, category) -> category.setDetail("Example Block Data", state.getBlock().getDescriptionId()));
	}
}
