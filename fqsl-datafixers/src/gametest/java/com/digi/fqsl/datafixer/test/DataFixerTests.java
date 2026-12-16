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
package com.digi.fqsl.datafixer.test;

import com.mojang.datafixers.DataFixerBuilder;

import net.minecraft.SharedConstants;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.storage.TagValueOutput;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.datafixer.api.ModDataFixers;

public final class DataFixerTests {
	private static int vanillaVersion() {
		return SharedConstants.getCurrentVersion().dataVersion().version();
	}

	private static CompoundTag fix(DataFixTypes type, CompoundTag tag) {
		return type.updateToCurrentVersion(DataFixers.getDataFixer(), tag, NbtUtils.getDataVersion(tag));
	}

	private static CompoundTag oldStructure(int modVersion) {
		CompoundTag state = new CompoundTag();
		state.putString("id", ExampleDataFixers.OLD_LAMP.toString());
		CompoundTag properties = new CompoundTag();
		properties.putString("glowing", "true");
		state.put("properties", properties);

		ListTag palette = new ListTag();
		palette.add(state);

		CompoundTag structure = new CompoundTag();
		structure.put("palette", palette);
		structure.put("blocks", new ListTag());
		structure.put("entities", new ListTag());
		structure.putInt("DataVersion", vanillaVersion());

		if (modVersion > 0) {
			CompoundTag versions = new CompoundTag();
			versions.putInt(ExampleDataFixers.MOD_ID, modVersion);
			structure.put("fqsl:DataVersions", versions);
		}

		return structure;
	}

	@GameTest
	public void blocksAndPropertiesAreRenamed(GameTestHelper helper) {
		CompoundTag fixed = fix(DataFixTypes.STRUCTURE, oldStructure(0));
		CompoundTag state = fixed.getListOrEmpty("palette").getCompoundOrEmpty(0);

		helper.assertValueEqual(state.getStringOr("id", ""), ExampleDataFixers.LAMP_ID.toString(), "block name");
		helper.assertValueEqual(state.getCompoundOrEmpty("properties").getStringOr("lit", ""), "true", "lit property");
		helper.assertTrue(state.getCompoundOrEmpty("properties").get("glowing") == null, "The old property should be gone");
		helper.assertValueEqual(ModDataFixers.getModDataVersion(fixed, ExampleDataFixers.MOD_ID), ExampleDataFixers.DATA_VERSION, "stored mod data version");
		helper.succeed();
	}

	@GameTest
	public void itemsAreRenamed(GameTestHelper helper) {
		CompoundTag stack = new CompoundTag();
		stack.putString("id", ExampleDataFixers.OLD_GEM.toString());
		stack.putInt("count", 3);
		stack.putByte("Slot", (byte) 0);
		ListTag inventory = new ListTag();
		inventory.add(stack);

		CompoundTag player = new CompoundTag();
		player.put("Inventory", inventory);
		player.putInt("DataVersion", vanillaVersion());

		CompoundTag fixed = fix(DataFixTypes.PLAYER, player);
		helper.assertValueEqual(fixed.getListOrEmpty("Inventory").getCompoundOrEmpty(0).getStringOr("id", ""), ExampleDataFixers.GEM_ID.toString(), "item id");
		helper.succeed();
	}

	@GameTest
	public void chunkPalettesAreRenamed(GameTestHelper helper) {
		CompoundTag litLamp = new CompoundTag();
		litLamp.putString("id", ExampleDataFixers.OLD_LAMP.toString());
		CompoundTag properties = new CompoundTag();
		properties.putString("glowing", "true");
		litLamp.put("properties", properties);

		ListTag palette = new ListTag();
		palette.add(StringTag.valueOf(ExampleDataFixers.OLD_LAMP.toString()));
		palette.add(litLamp);
		CompoundTag blockStates = new CompoundTag();
		blockStates.put("palette", palette);

		CompoundTag section = new CompoundTag();
		section.putByte("Y", (byte) 0);
		section.put("block_states", blockStates);
		ListTag sections = new ListTag();
		sections.add(section);

		CompoundTag chunk = new CompoundTag();
		chunk.put("sections", sections);
		chunk.putString("Status", "minecraft:full");
		chunk.putInt("DataVersion", vanillaVersion());

		ListTag fixed = fix(DataFixTypes.CHUNK, chunk).getListOrEmpty("sections").getCompoundOrEmpty(0).getCompoundOrEmpty("block_states").getListOrEmpty("palette");
		helper.assertValueEqual(fixed.getStringOr(0, ""), ExampleDataFixers.LAMP_ID.toString(), "default state saved as a plain id");
		helper.assertValueEqual(fixed.getCompoundOrEmpty(1).getStringOr("id", ""), ExampleDataFixers.LAMP_ID.toString(), "lit state name");
		helper.assertValueEqual(fixed.getCompoundOrEmpty(1).getCompoundOrEmpty("properties").getStringOr("lit", ""), "true", "lit state property");
		helper.succeed();
	}

	@GameTest
	public void biomesAreRenamed(GameTestHelper helper) {
		ListTag biomePalette = new ListTag();
		biomePalette.add(StringTag.valueOf(ExampleDataFixers.OLD_BIOME.toString()));
		CompoundTag biomes = new CompoundTag();
		biomes.put("palette", biomePalette);

		CompoundTag section = new CompoundTag();
		section.putByte("Y", (byte) 0);
		section.put("biomes", biomes);
		ListTag sections = new ListTag();
		sections.add(section);

		CompoundTag chunk = new CompoundTag();
		chunk.put("sections", sections);
		chunk.putString("Status", "minecraft:full");
		chunk.putInt("DataVersion", vanillaVersion());

		CompoundTag fixed = fix(DataFixTypes.CHUNK, chunk);
		String biome = fixed.getListOrEmpty("sections").getCompoundOrEmpty(0).getCompoundOrEmpty("biomes").getListOrEmpty("palette").getStringOr(0, "");
		helper.assertValueEqual(biome, "minecraft:swamp", "biome");
		helper.succeed();
	}

	@GameTest
	public void fixedDataIsNotFixedAgain(GameTestHelper helper) {
		CompoundTag fixed = fix(DataFixTypes.STRUCTURE, oldStructure(ExampleDataFixers.DATA_VERSION));
		String name = fixed.getListOrEmpty("palette").getCompoundOrEmpty(0).getStringOr("id", "");

		helper.assertValueEqual(name, ExampleDataFixers.OLD_LAMP.toString(), "block name in data already at version 1");
		helper.succeed();
	}

	@GameTest
	public void currentDataIsStamped(GameTestHelper helper) {
		CompoundTag tag = NbtUtils.addCurrentDataVersion(new CompoundTag());
		helper.assertValueEqual(ModDataFixers.getModDataVersion(tag, ExampleDataFixers.MOD_ID), ExampleDataFixers.DATA_VERSION, "version on a tag");

		TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
		NbtUtils.addCurrentDataVersion(output);
		helper.assertValueEqual(ModDataFixers.getModDataVersion(output.buildResult(), ExampleDataFixers.MOD_ID), ExampleDataFixers.DATA_VERSION, "version through a value output");

		CompoundTag older = NbtUtils.addDataVersion(new CompoundTag(), vanillaVersion() - 1);
		helper.assertTrue(older.get("fqsl:DataVersions") == null, "Data written for an older Minecraft version shouldn't claim current mod versions");
		helper.succeed();
	}

	@GameTest
	public void lateRegistrationFails(GameTestHelper helper) {
		DataFixerBuilder builder = new DataFixerBuilder(1);
		ModDataFixers.createBaseSchema(builder);

		try {
			ModDataFixers.registerFixer(ExampleDataFixers.MOD_ID, 1, builder.build().fixer());
		} catch (IllegalStateException expected) {
			helper.succeed();
			return;
		}

		helper.fail("Registering a fixer after data was fixed should fail");
	}
}
