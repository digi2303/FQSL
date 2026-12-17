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

import java.util.List;
import java.util.Map;

import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.schemas.Schema;

import net.minecraft.SharedConstants;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.level.storage.TagValueOutput;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.datafixer.api.ModDataFixers;
import com.digi.fqsl.datafixer.api.SimpleFixes;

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

	private static CompoundTag named(Identifier id) {
		CompoundTag tag = new CompoundTag();
		tag.putString("id", id.toString());
		return tag;
	}

	private static ListTag listOf(Tag... elements) {
		ListTag list = new ListTag();
		list.addAll(List.of(elements));
		return list;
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
	public void entitiesAndPassengersAreRenamed(GameTestHelper helper) {
		CompoundTag gem = named(ExampleDataFixers.OLD_GEM);
		gem.putInt("count", 1);
		CompoundTag equipment = new CompoundTag();
		equipment.put("mainhand", gem);

		CompoundTag passenger = named(ExampleDataFixers.OLD_WISP);
		passenger.put("equipment", equipment);
		CompoundTag pig = named(Identifier.withDefaultNamespace("pig"));
		pig.put("Passengers", listOf(passenger));

		CompoundTag chunk = new CompoundTag();
		chunk.put("Entities", listOf(named(ExampleDataFixers.OLD_WISP), pig));
		chunk.put("Position", new IntArrayTag(new int[] {0, 0}));
		chunk.putInt("DataVersion", vanillaVersion());

		ListTag entities = fix(DataFixTypes.ENTITY_CHUNK, chunk).getListOrEmpty("Entities");
		CompoundTag fixedPassenger = entities.getCompoundOrEmpty(1).getListOrEmpty("Passengers").getCompoundOrEmpty(0);
		helper.assertValueEqual(entities.getCompoundOrEmpty(0).getStringOr("id", ""), ExampleDataFixers.WISP_ID.toString(), "entity id");
		helper.assertValueEqual(fixedPassenger.getStringOr("id", ""), ExampleDataFixers.WISP_ID.toString(), "passenger id");
		helper.assertValueEqual(fixedPassenger.getCompoundOrEmpty("equipment").getCompoundOrEmpty("mainhand").getStringOr("id", ""), ExampleDataFixers.GEM_ID.toString(), "item held by the renamed entity");
		helper.succeed();
	}

	@GameTest
	public void spawnerEntitiesAreRenamed(GameTestHelper helper) {
		CompoundTag spawnData = new CompoundTag();
		spawnData.put("entity", named(ExampleDataFixers.OLD_WISP));
		CompoundTag potential = new CompoundTag();
		potential.put("data", spawnData.copy());
		potential.putInt("weight", 1);

		CompoundTag spawner = named(Identifier.withDefaultNamespace("mob_spawner"));
		spawner.put("SpawnData", spawnData);
		spawner.put("SpawnPotentials", listOf(potential));
		spawner.putInt("x", 0);
		spawner.putInt("y", 0);
		spawner.putInt("z", 0);

		CompoundTag chunk = new CompoundTag();
		chunk.put("block_entities", listOf(spawner));
		chunk.putString("Status", "minecraft:full");
		chunk.putInt("DataVersion", vanillaVersion());

		CompoundTag fixed = fix(DataFixTypes.CHUNK, chunk).getListOrEmpty("block_entities").getCompoundOrEmpty(0);
		String next = fixed.getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getStringOr("id", "");
		String potentialId = fixed.getListOrEmpty("SpawnPotentials").getCompoundOrEmpty(0).getCompoundOrEmpty("data").getCompoundOrEmpty("entity").getStringOr("id", "");
		helper.assertValueEqual(next, ExampleDataFixers.WISP_ID.toString(), "next spawn");
		helper.assertValueEqual(potentialId, ExampleDataFixers.WISP_ID.toString(), "spawn potential");
		helper.succeed();
	}

	@GameTest
	public void spawnEggEntitiesAreRenamed(GameTestHelper helper) {
		CompoundTag components = new CompoundTag();
		components.put("minecraft:entity_data", named(ExampleDataFixers.OLD_WISP));
		CompoundTag egg = named(Identifier.withDefaultNamespace("allay_spawn_egg"));
		egg.putInt("count", 1);
		egg.putByte("Slot", (byte) 0);
		egg.put("components", components);

		CompoundTag player = new CompoundTag();
		player.put("Inventory", listOf(egg));
		player.putInt("DataVersion", vanillaVersion());

		CompoundTag fixed = fix(DataFixTypes.PLAYER, player).getListOrEmpty("Inventory").getCompoundOrEmpty(0);
		String entity = fixed.getCompoundOrEmpty("components").getCompoundOrEmpty("minecraft:entity_data").getStringOr("id", "");
		helper.assertValueEqual(entity, ExampleDataFixers.WISP_ID.toString(), "spawn egg entity");
		helper.succeed();
	}

	@GameTest
	public void killStatisticsAreRenamed(GameTestHelper helper) {
		CompoundTag killed = new CompoundTag();
		killed.putInt(ExampleDataFixers.OLD_WISP.toString(), 3);
		CompoundTag killedBy = new CompoundTag();
		killedBy.putInt(ExampleDataFixers.OLD_WISP.toString(), 1);
		CompoundTag stats = new CompoundTag();
		stats.put("minecraft:killed", killed);
		stats.put("minecraft:killed_by", killedBy);

		CompoundTag file = new CompoundTag();
		file.put("stats", stats);
		file.putInt("DataVersion", vanillaVersion());

		CompoundTag fixed = fix(DataFixTypes.STATS, file).getCompoundOrEmpty("stats");
		helper.assertValueEqual(fixed.getCompoundOrEmpty("minecraft:killed").getIntOr(ExampleDataFixers.WISP_ID.toString(), 0), 3, "killed count");
		helper.assertValueEqual(fixed.getCompoundOrEmpty("minecraft:killed_by").getIntOr(ExampleDataFixers.WISP_ID.toString(), 0), 1, "killed by count");
		helper.assertTrue(fixed.getCompoundOrEmpty("minecraft:killed").get(ExampleDataFixers.OLD_WISP.toString()) == null, "The old entity id should be gone from the statistics");
		helper.succeed();
	}

	@GameTest
	public void unknownEntitiesAreRejected(GameTestHelper helper) {
		DataFixerBuilder builder = new DataFixerBuilder(1);
		ModDataFixers.createBaseSchema(builder);
		Schema version1 = builder.addSchema(1, NamespacedSchema::new);

		try {
			SimpleFixes.addEntityRenameFix(builder, "Rename an entity the schema doesn't know", Map.of(ExampleDataFixers.OLD_WISP, ExampleDataFixers.WISP_ID), version1);
		} catch (IllegalArgumentException expected) {
			helper.succeed();
			return;
		}

		helper.fail("A rename of entities missing from the schema should fail");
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
