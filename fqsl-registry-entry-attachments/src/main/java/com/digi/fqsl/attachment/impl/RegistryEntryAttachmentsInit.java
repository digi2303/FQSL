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
package com.digi.fqsl.attachment.impl;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.server.packs.PackType;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

@ApiStatus.Internal
public final class RegistryEntryAttachmentsInit implements ModInitializer {
	@Override
	public void onInitialize() {
		ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(AttachmentLoader.ID, new AttachmentLoader(PackType.SERVER_DATA));
		PayloadTypeRegistry.clientboundPlay().registerLarge(AttachmentSyncPayload.TYPE, AttachmentSyncPayload.CODEC, AttachmentSyncPayload.MAX_SIZE);

		ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
			boolean sharesValues = player.level().getServer().isSingleplayerOwner(player.nameAndId());

			if (!sharesValues && ServerPlayNetworking.canSend(player, AttachmentSyncPayload.TYPE)) {
				ServerPlayNetworking.send(player, AttachmentSyncPayload.fromDataValues());
			}
		});

		CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> AttachmentRegistry.all().forEach(RegistryEntryAttachmentImpl::clearCache));
	}
}
