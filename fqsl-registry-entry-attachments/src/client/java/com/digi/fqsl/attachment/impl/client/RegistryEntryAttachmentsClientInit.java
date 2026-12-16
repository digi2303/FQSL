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
package com.digi.fqsl.attachment.impl.client;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.server.packs.PackType;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

import com.digi.fqsl.attachment.api.RegistryEntryAttachment;
import com.digi.fqsl.attachment.impl.AttachmentLoader;
import com.digi.fqsl.attachment.impl.AttachmentRegistry;
import com.digi.fqsl.attachment.impl.AttachmentSyncPayload;
import com.digi.fqsl.attachment.impl.AttachmentValues;

@ApiStatus.Internal
public final class RegistryEntryAttachmentsClientInit implements ClientModInitializer {
	private static volatile boolean receivedFromServer;

	@Override
	public void onInitializeClient() {
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(AttachmentLoader.ID, new AttachmentLoader(PackType.CLIENT_RESOURCES));

		ClientPlayNetworking.registerGlobalReceiver(AttachmentSyncPayload.TYPE, (payload, context) -> {
			payload.apply();
			receivedFromServer = true;
		});

		ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> {
			if (receivedFromServer) {
				receivedFromServer = false;
				AttachmentRegistry.all()
						.filter(attachment -> attachment.side() == RegistryEntryAttachment.Side.COMMON)
						.forEach(attachment -> attachment.setDataValues(new AttachmentValues<>()));
			}
		});
	}
}
