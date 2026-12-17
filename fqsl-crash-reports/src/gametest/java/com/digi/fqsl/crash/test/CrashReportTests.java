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

import net.minecraft.CrashReport;
import net.minecraft.CrashReportUtil;
import net.minecraft.ReportType;
import net.minecraft.SystemReport;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public final class CrashReportTests {
	private static CrashReport report() {
		return CrashReport.forThrowable(new RuntimeException("Example crash"), "Testing crash report details");
	}

	private static void assertContains(GameTestHelper helper, String text, String expected) {
		helper.assertTrue(text.contains(expected), "The report should contain \"" + expected + "\":\n" + text);
	}

	@GameTest
	public void systemDetails(GameTestHelper helper) {
		assertContains(helper, new SystemReport().toLineSeparatedString(), "Example Mod Mode: testing");
		helper.succeed();
	}

	@GameTest
	public void reportDetailsAreAddedOnce(GameTestHelper helper) {
		CrashReport report = report();
		report.getFriendlyReport(ReportType.CRASH);
		String text = report.getFriendlyReport(ReportType.CRASH);

		assertContains(helper, text, "-- Example Mod --");
		assertContains(helper, text, "Loaded widgets: 3");
		helper.assertTrue(text.indexOf("-- Example Mod --") == text.lastIndexOf("-- Example Mod --"), "The section should only be added once");
		helper.succeed();
	}

	@GameTest
	public void levelDetails(GameTestHelper helper) {
		CrashReport report = report();
		helper.getLevel().fillReportDetails(report);
		assertContains(helper, report.getDetails(), "Example Level Data: minecraft:overworld");
		helper.succeed();
	}

	@GameTest
	public void entityDetails(GameTestHelper helper) {
		Entity pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 1));
		CrashReport report = report();
		pig.fillCrashReportCategory(report.addCategory("Entity being ticked"));
		assertContains(helper, report.getDetails(), "Example Entity Data: ");
		helper.succeed();
	}

	@GameTest
	public void blockEntityDetails(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		helper.setBlock(pos, Blocks.CHEST);
		CrashReport report = report();
		helper.getBlockEntity(pos, BlockEntity.class).fillCrashReportCategory(report.addCategory("Block entity being ticked"));
		assertContains(helper, report.getDetails(), "Example Block Entity Data: minecraft:chest");
		helper.succeed();
	}

	@GameTest
	public void blockDetails(GameTestHelper helper) {
		CrashReport report = report();
		CrashReportUtil.populateBlockDetails(report.addCategory("Block being updated"), helper.getLevel(), helper.absolutePos(BlockPos.ZERO), Blocks.STONE.defaultBlockState());
		assertContains(helper, report.getDetails(), "Example Block Data: block.minecraft.stone");
		helper.succeed();
	}

	@GameTest
	public void failingListenerIsReported(GameTestHelper helper) {
		CrashReport report = report();
		CrashReportUtil.populateBlockDetails(report.addCategory("Block being updated"), helper.getLevel(), helper.absolutePos(BlockPos.ZERO), Blocks.BEDROCK.defaultBlockState());
		String text = report.getDetails();

		assertContains(helper, text, "Failed listener com.digi.fqsl.crash.test.ExampleCrashDetails");
		assertContains(helper, text, "Bedrock details are broken");
		assertContains(helper, text, "Example Block Data: block.minecraft.bedrock");
		helper.succeed();
	}
}
