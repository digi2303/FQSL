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

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;

import com.digi.fqsl.datafixer.api.ModDataFixers;

public final class ClientDataFixerTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		TestWorldSave save;
		BlockPos lampPos;
		BlockPos chestPos;
		UUID wisp;

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			save = singleplayer.getWorldSave();
			BlockPos[] positions = singleplayer.getServer().computeOnServer(server -> {
				Level level = server.overworld();
				BlockPos origin = server.getPlayerList().getPlayers().getFirst().blockPosition();
				BlockPos lamp = origin.east(2);
				BlockPos chest = origin.east(4);
				level.setBlockAndUpdate(lamp, ExampleDataFixers.LAMP.defaultBlockState().setValue(LampBlock.LIT, true));
				level.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
				((Container) level.getBlockEntity(chest)).setItem(0, new ItemStack(ExampleDataFixers.RED_GEM, 3));
				return new BlockPos[] {lamp, chest};
			});
			lampPos = positions[0];
			chestPos = positions[1];
			wisp = singleplayer.getServer().computeOnServer(server -> ExampleDataFixers.WILL_O_WISP.spawn(server.overworld(), lampPos.west(4), EntitySpawnReason.COMMAND).getUUID());
		}

		// Turn the save into one written before the rename, at mod data version 0.
		int changedChunks = rewriteChunks(save.getSaveDirectory(), "region", ClientDataFixerTest::downgrade);
		int changedEntityChunks = rewriteChunks(save.getSaveDirectory(), "entities", ClientDataFixerTest::downgrade);

		if (changedChunks == 0 || changedEntityChunks == 0) {
			throw new AssertionError("No saved chunk contained the lamp, the gem or the wisp, so there was nothing to fix");
		}

		try (TestSingleplayerContext singleplayer = save.open()) {
			singleplayer.getServer().runOnServer(server -> {
				Level level = server.overworld();
				BlockState lamp = level.getBlockState(lampPos);

				if (!lamp.is(ExampleDataFixers.LAMP) || !lamp.getValue(LampBlock.LIT)) {
					throw new AssertionError("The old glowstone_lamp[glowing=true] should load as a lit lamp, got " + lamp);
				}

				ItemStack gems = ((Container) level.getBlockEntity(chestPos)).getItem(0);

				if (!gems.is(ExampleDataFixers.RED_GEM) || gems.getCount() != 3) {
					throw new AssertionError("The chest's old rubies should load as 3 red gems, got " + gems);
				}

				level.setBlockAndUpdate(lampPos.above(), Blocks.STONE.defaultBlockState());
			});

			for (int tick = 0; singleplayer.getServer().computeOnServer(server -> server.overworld().getEntity(wisp) == null); tick++) {
				if (tick > 200) {
					throw new AssertionError("The old wisp never loaded");
				}

				context.waitTick();
			}

			singleplayer.getServer().runOnServer(server -> {
				Entity loaded = server.overworld().getEntity(wisp);

				if (loaded.getType() != ExampleDataFixers.WILL_O_WISP) {
					throw new AssertionError("The old wisp should load as a will-o'-wisp, got " + loaded.getType());
				}
			});
		}

		rewriteChunks(save.getSaveDirectory(), "region", chunk -> {
			if (containsString(chunk, ExampleDataFixers.LAMP_ID.toString()) && ModDataFixers.getModDataVersion(chunk, ExampleDataFixers.MOD_ID) != ExampleDataFixers.DATA_VERSION) {
				throw new AssertionError("A chunk saved after fixing should store mod data version " + ExampleDataFixers.DATA_VERSION);
			}

			return null;
		});
	}

	private static @Nullable CompoundTag downgrade(CompoundTag chunk) {
		if (Stream.of(ExampleDataFixers.LAMP_ID, ExampleDataFixers.GEM_ID, ExampleDataFixers.WISP_ID).noneMatch(id -> containsString(chunk, id.toString()))) {
			return null;
		}

		CompoundTag old = (CompoundTag) rename(chunk);
		CompoundTag versions = new CompoundTag();
		versions.putInt(ExampleDataFixers.MOD_ID, 0);
		old.put("fqsl:DataVersions", versions);
		return old;
	}

	private static Tag rename(Tag tag) {
		return switch (tag) {
			case StringTag(String value) when value.equals(ExampleDataFixers.LAMP_ID.toString()) -> StringTag.valueOf(ExampleDataFixers.OLD_LAMP.toString());
			case StringTag(String value) when value.equals(ExampleDataFixers.GEM_ID.toString()) -> StringTag.valueOf(ExampleDataFixers.OLD_GEM.toString());
			case StringTag(String value) when value.equals(ExampleDataFixers.WISP_ID.toString()) -> StringTag.valueOf(ExampleDataFixers.OLD_WISP.toString());
			case CompoundTag compound -> {
				CompoundTag renamed = new CompoundTag();
				compound.keySet().forEach(key -> renamed.put(key, rename(compound.get(key))));

				if (renamed.getStringOr("id", "").equals(ExampleDataFixers.OLD_LAMP.toString())) {
					CompoundTag properties = renamed.getCompoundOrEmpty("properties");
					properties.putString("glowing", properties.getStringOr("lit", "false"));
					properties.remove("lit");
				}

				yield renamed;
			}
			case ListTag list -> {
				ListTag renamed = new ListTag();
				list.forEach(element -> renamed.add(rename(element)));
				yield renamed;
			}
			default -> tag;
		};
	}

	private static boolean containsString(Tag tag, String value) {
		return switch (tag) {
			case StringTag(String string) -> string.equals(value);
			case CompoundTag compound -> compound.keySet().stream().anyMatch(key -> containsString(compound.get(key), value));
			case ListTag list -> list.stream().anyMatch(element -> containsString(element, value));
			default -> false;
		};
	}

	private static int rewriteChunks(Path saveDirectory, String folder, Function<CompoundTag, @Nullable CompoundTag> rewrite) {
		Path regionDirectory = saveDirectory.resolve("dimensions/minecraft/overworld").resolve(folder);
		RegionStorageInfo info = new RegionStorageInfo(saveDirectory.getFileName().toString(), Level.OVERWORLD, folder);
		int changed = 0;

		try (Stream<Path> files = Files.list(regionDirectory)) {
			for (Path file : files.filter(path -> path.toString().endsWith(".mca")).toList()) {
				try (RegionFile region = new RegionFile(info, file, regionDirectory, true)) {
					for (ChunkPos pos : chunksIn(file)) {
						CompoundTag chunk;

						try (DataInputStream input = region.getChunkDataInputStream(pos)) {
							if (input == null) {
								continue;
							}

							chunk = NbtIo.read(input);
						}

						CompoundTag rewritten = rewrite.apply(chunk);

						if (rewritten != null) {
							try (DataOutputStream output = region.getChunkDataOutputStream(pos)) {
								NbtIo.write(rewritten, output);
							}

							changed++;
						}
					}
				}
			}
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}

		return changed;
	}

	private static List<ChunkPos> chunksIn(Path regionFile) {
		String[] parts = regionFile.getFileName().toString().split("\\.");
		int regionX = Integer.parseInt(parts[1]);
		int regionZ = Integer.parseInt(parts[2]);
		return IntStream.range(0, 32 * 32)
				.mapToObj(i -> new ChunkPos(regionX * 32 + i % 32, regionZ * 32 + i / 32))
				.toList();
	}
}
