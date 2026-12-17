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
package com.digi.fqsl.crash.api;

import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.SystemReport;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import com.digi.fqsl.crash.impl.CrashReportListeners;

public final class CrashReportEvents {
	public static final Event<SystemDetails> SYSTEM_DETAILS = EventFactory.createArrayBacked(SystemDetails.class, listeners -> report -> {
		for (SystemDetails listener : listeners) {
			CrashReportListeners.run(listener, () -> listener.addDetails(report), report);
		}
	});

	public static final Event<ReportDetails> REPORT_DETAILS = EventFactory.createArrayBacked(ReportDetails.class, listeners -> report -> {
		for (ReportDetails listener : listeners) {
			CrashReportListeners.run(listener, () -> listener.addDetails(report), report);
		}
	});

	public static final Event<LevelDetails> LEVEL_DETAILS = EventFactory.createArrayBacked(LevelDetails.class, listeners -> (level, category) -> {
		for (LevelDetails listener : listeners) {
			CrashReportListeners.run(listener, () -> listener.addDetails(level, category), category);
		}
	});

	public static final Event<EntityDetails> ENTITY_DETAILS = EventFactory.createArrayBacked(EntityDetails.class, listeners -> (entity, category) -> {
		for (EntityDetails listener : listeners) {
			CrashReportListeners.run(listener, () -> listener.addDetails(entity, category), category);
		}
	});

	public static final Event<BlockEntityDetails> BLOCK_ENTITY_DETAILS = EventFactory.createArrayBacked(BlockEntityDetails.class, listeners -> (blockEntity, category) -> {
		for (BlockEntityDetails listener : listeners) {
			CrashReportListeners.run(listener, () -> listener.addDetails(blockEntity, category), category);
		}
	});

	public static final Event<BlockDetails> BLOCK_DETAILS = EventFactory.createArrayBacked(BlockDetails.class, listeners -> (level, pos, state, category) -> {
		for (BlockDetails listener : listeners) {
			CrashReportListeners.run(listener, () -> listener.addDetails(level, pos, state, category), category);
		}
	});

	private CrashReportEvents() {
	}

	@FunctionalInterface
	public interface SystemDetails {
		void addDetails(SystemReport report);
	}

	@FunctionalInterface
	public interface ReportDetails {
		void addDetails(CrashReport report);
	}

	@FunctionalInterface
	public interface LevelDetails {
		void addDetails(Level level, CrashReportCategory category);
	}

	@FunctionalInterface
	public interface EntityDetails {
		void addDetails(Entity entity, CrashReportCategory category);
	}

	@FunctionalInterface
	public interface BlockEntityDetails {
		void addDetails(BlockEntity blockEntity, CrashReportCategory category);
	}

	@FunctionalInterface
	public interface BlockDetails {
		void addDetails(LevelHeightAccessor level, BlockPos pos, BlockState state, CrashReportCategory category);
	}
}
