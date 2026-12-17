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
package com.digi.fqsl.attachment.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.netty.buffer.Unpooled;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.digi.fqsl.attachment.api.RegistryEntryAttachment;
import com.digi.fqsl.attachment.impl.AttachmentSyncPayload;

public final class AttachmentTests {
	@GameTest
	public void codeValueIsUsed(GameTestHelper helper) {
		helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.STONE), Optional.of(50), "stone weight");
		helper.succeed();
	}

	@GameTest
	public void dataPackValueBeatsCodeValue(GameTestHelper helper) {
		helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.DIRT), Optional.of(7), "dirt weight");
		helper.succeed();
	}

	@GameTest
	public void tagValueAppliesToTaggedEntries(GameTestHelper helper) {
		helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.BIRCH_LOG), Optional.of(4), "birch log weight");
		helper.succeed();
	}

	@GameTest
	public void entryValueBeatsTagValue(GameTestHelper helper) {
		helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.OAK_LOG), Optional.of(9), "oak log weight");
		helper.succeed();
	}

	@GameTest
	public void defaultValueFillsTheRest(GameTestHelper helper) {
		helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.GLASS), Optional.of(10), "glass weight");
		helper.succeed();
	}

	@GameTest
	public void customCodecValuesLoad(GameTestHelper helper) {
		helper.assertValueEqual(ExampleAttachments.GLOW.get(Blocks.GLOWSTONE), Optional.of(new Glow(15, true)), "glowstone glow");
		helper.assertValueEqual(ExampleAttachments.GLOW.get(Blocks.SEA_LANTERN), Optional.of(new Glow(12, false)), "sea lantern glow");
		helper.succeed();
	}

	@GameTest
	public void entriesListOnlyExplicitValues(GameTestHelper helper) {
		helper.assertTrue(ExampleAttachments.WEIGHT.entries().anyMatch(entry -> entry.entry() == Blocks.STONE), "Stone is missing from the entries");
		helper.assertFalse(ExampleAttachments.WEIGHT.entries().anyMatch(entry -> entry.entry() == Blocks.GLASS), "Glass only has the default value but is listed");
		helper.succeed();
	}

	@GameTest
	public void replaceDropsLowerPriorityValues(GameTestHelper helper) {
		helper.assertValueEqual(ExampleAttachments.HARDNESS_LEVEL.get(Blocks.STONE), Optional.empty(), "stone hardness level");
		helper.assertValueEqual(ExampleAttachments.HARDNESS_LEVEL.get(Blocks.DIRT), Optional.of(3), "dirt hardness level");
		helper.succeed();
	}

	@GameTest
	public void equalEntriesKeepSeparateValues(GameTestHelper helper) {
		GameEvent eat = GameEvent.EAT.value();
		GameEvent step = GameEvent.STEP.value();

		helper.assertTrue(eat.equals(step), "This test needs two game events that are equal records");
		helper.assertValueEqual(ExampleAttachments.LOUDNESS.get(eat), Optional.of(5), "eat loudness");
		helper.assertValueEqual(ExampleAttachments.LOUDNESS.get(step), Optional.empty(), "step loudness");
		helper.succeed();
	}

	@GameTest
	public void validatorRejectsEntries(GameTestHelper helper) {
		helper.assertValueEqual(ExampleAttachments.STRIP_TIME.get(Blocks.OAK_LOG), Optional.of(40), "oak log strip time");
		helper.assertValueEqual(ExampleAttachments.STRIP_TIME.get(Blocks.BIRCH_LOG), Optional.of(20), "birch log default strip time");
		helper.assertValueEqual(ExampleAttachments.STRIP_TIME.get(Blocks.STONE), Optional.empty(), "strip time of stone, which the validator rejects");
		helper.assertFalse(ExampleAttachments.STRIP_TIME.entries().anyMatch(entry -> entry.entry() == Blocks.STONE), "Stone is listed though the validator rejects it");

		try {
			ExampleAttachments.STRIP_TIME.put(Blocks.DIRT, 10);
		} catch (IllegalArgumentException expected) {
			helper.succeed();
			return;
		}

		helper.fail("A code value for an entry the validator rejects was accepted");
	}

	@GameTest
	public void filterTagRemovesEveryValue(GameTestHelper helper) {
		helper.assertValueEqual(ExampleAttachments.WEIGHT.filterTag().location(), Identifier.fromNamespaceAndPath("example", "filter/weight"), "filter tag");
		helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.GRAVEL), Optional.empty(), "gravel weight from a data pack");
		helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.SPRUCE_LOG), Optional.empty(), "spruce log weight from a tag value");
		helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.CLAY), Optional.empty(), "clay weight from code");
		helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.SAND), Optional.empty(), "sand weight from the default");
		helper.assertFalse(ExampleAttachments.WEIGHT.entries().anyMatch(entry -> entry.entry() == Blocks.GRAVEL || entry.entry() == Blocks.CLAY), "Filtered entries are listed");
		helper.succeed();
	}

	@GameTest
	public void filtersFollowTagReloads(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		PackRepository packs = server.getPackRepository();
		List<String> selected = List.copyOf(packs.getSelectedIds());
		String morePack = packs.getAvailableIds().stream()
				.filter(id -> id.contains(ExampleAttachments.MORE_FILTERS.getPath()))
				.findFirst()
				.orElseThrow(() -> helper.assertionException(Component.literal("The more_filters pack isn't available")));

		List<String> withoutMoreFilters = selected.stream().filter(id -> !id.equals(morePack)).toList();
		List<String> withMoreFilters = new ArrayList<>(withoutMoreFilters);
		withMoreFilters.add(morePack);

		try {
			server.reloadResources(withoutMoreFilters).join();
			helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.COBBLESTONE), Optional.of(10), "cobblestone weight without the more_filters pack");
			server.reloadResources(withMoreFilters).join();
			helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.COBBLESTONE), Optional.empty(), "cobblestone weight once the filter tag has it");
			server.reloadResources(withoutMoreFilters).join();
			helper.assertValueEqual(ExampleAttachments.WEIGHT.get(Blocks.COBBLESTONE), Optional.of(10), "cobblestone weight after the filter tag dropped it");
		} finally {
			server.reloadResources(selected).join();
		}

		helper.succeed();
	}

	@GameTest
	public void attachmentCanBeLookedUpById(GameTestHelper helper) {
		Optional<RegistryEntryAttachment<Block, Integer>> found = RegistryEntryAttachment.get(ExampleAttachments.WEIGHT.registry(), ExampleAttachments.WEIGHT.id());
		helper.assertValueEqual(found, Optional.of(ExampleAttachments.WEIGHT), "attachment");
		helper.succeed();
	}

	@GameTest
	public void dynamicRegistriesAreRejected(GameTestHelper helper) {
		var biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
		RegistryEntryAttachment.Builder<?, Boolean> builder = RegistryEntryAttachment.booleanBuilder(biomes, Identifier.fromNamespaceAndPath("example", "rainy"));

		try {
			builder.build();
		} catch (IllegalArgumentException expected) {
			helper.succeed();
			return;
		}

		helper.fail("An attachment on the biome registry was accepted");
	}

	@GameTest
	public void syncPayloadRoundTrips(GameTestHelper helper) {
		RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());

		try {
			AttachmentSyncPayload sent = AttachmentSyncPayload.fromDataValues();
			AttachmentSyncPayload.CODEC.encode(buf, sent);
			AttachmentSyncPayload received = AttachmentSyncPayload.CODEC.decode(buf);

			AttachmentSyncPayload.Synced<?, ?> weight = received.attachments().stream()
					.filter(synced -> synced.attachment() == ExampleAttachments.WEIGHT)
					.findFirst()
					.orElseThrow(() -> helper.assertionException(Component.literal("The weight attachment wasn't synced")));

			helper.assertValueEqual(weight.values().entries(), Map.of(Blocks.DIRT, 7, Blocks.OAK_LOG, 9), "synced entries, without the filtered gravel");
			helper.assertFalse(received.attachments().stream().anyMatch(synced -> synced.attachment() == ExampleAttachments.HARDNESS_LEVEL), "A server-only attachment was synced");
		} finally {
			buf.release();
		}

		helper.succeed();
	}
}
