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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.netty.buffer.Unpooled;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;

import com.digi.fqsl.attachment.api.RegistryEntryAttachment;
import com.digi.fqsl.base.impl.Fqsl;

@ApiStatus.Internal
public record AttachmentSyncPayload(List<Synced<?, ?>> attachments) implements CustomPacketPayload {
	public static final Type<AttachmentSyncPayload> TYPE = new Type<>(Fqsl.id("registry_entry_attachments"));
	public static final StreamCodec<RegistryFriendlyByteBuf, AttachmentSyncPayload> CODEC = StreamCodec.of(AttachmentSyncPayload::write, AttachmentSyncPayload::read);
	public static final int MAX_SIZE = 8 * 1024 * 1024;
	private static final Logger LOGGER = Fqsl.logger("Registry Entry Attachments");

	public static AttachmentSyncPayload fromDataValues() {
		return new AttachmentSyncPayload(AttachmentRegistry.all()
				.filter(attachment -> attachment.side() == RegistryEntryAttachment.Side.COMMON)
				.<Synced<?, ?>>map(Synced::of)
				.toList());
	}

	public void apply() {
		this.attachments.forEach(Synced::apply);
	}

	@Override
	public Type<AttachmentSyncPayload> type() {
		return TYPE;
	}

	private static void write(RegistryFriendlyByteBuf buf, AttachmentSyncPayload payload) {
		buf.writeVarInt(payload.attachments.size());

		for (Synced<?, ?> synced : payload.attachments) {
			buf.writeIdentifier(synced.attachment.registry().key().identifier());
			buf.writeIdentifier(synced.attachment.id());

			RegistryFriendlyByteBuf body = new RegistryFriendlyByteBuf(Unpooled.buffer(), buf.registries(), buf.ids());

			try {
				synced.write(body);
				buf.writeVarInt(body.readableBytes());
				buf.writeBytes(body);
			} finally {
				body.release();
			}
		}
	}

	private static AttachmentSyncPayload read(RegistryFriendlyByteBuf buf) {
		int count = buf.readVarInt();
		List<Synced<?, ?>> attachments = new ArrayList<>(count);

		for (int i = 0; i < count; i++) {
			Identifier registryId = buf.readIdentifier();
			Identifier attachmentId = buf.readIdentifier();
			RegistryFriendlyByteBuf body = new RegistryFriendlyByteBuf(buf.readSlice(buf.readVarInt()), buf.registries(), buf.ids());

			AttachmentRegistry.find(registryId, attachmentId).ifPresentOrElse(
					attachment -> attachments.add(Synced.read(attachment, body)),
					() -> LOGGER.warn("The server sent values for attachment {} on {}, which this client doesn't have", attachmentId, registryId));
		}

		return new AttachmentSyncPayload(List.copyOf(attachments));
	}

	public record Synced<R, V>(RegistryEntryAttachmentImpl<R, V> attachment, AttachmentValues<R, V> values) {
		static <R, V> Synced<R, V> of(RegistryEntryAttachmentImpl<R, V> attachment) {
			return new Synced<>(attachment, attachment.dataValuesToSync());
		}

		static <R, V> Synced<R, V> read(RegistryEntryAttachmentImpl<R, V> attachment, RegistryFriendlyByteBuf buf) {
			AttachmentValues<R, V> values = new AttachmentValues<>();
			int entries = buf.readVarInt();

			for (int i = 0; i < entries; i++) {
				Identifier id = buf.readIdentifier();
				V value = attachment.streamCodec().decode(buf);
				attachment.registry().getOptional(id).ifPresent(entry -> values.put(entry, value));
			}

			int tags = buf.readVarInt();

			for (int i = 0; i < tags; i++) {
				TagKey<R> tag = TagKey.create(attachment.registry().key(), buf.readIdentifier());
				values.put(tag, attachment.streamCodec().decode(buf));
			}

			return new Synced<>(attachment, values);
		}

		void write(RegistryFriendlyByteBuf buf) {
			buf.writeVarInt(this.values.entries().size());

			for (Map.Entry<R, V> entry : this.values.entries().entrySet()) {
				buf.writeIdentifier(this.attachment.registry().getKey(entry.getKey()));
				this.attachment.streamCodec().encode(buf, entry.getValue());
			}

			buf.writeVarInt(this.values.tags().size());

			for (Map.Entry<TagKey<R>, V> tag : this.values.tags().entrySet()) {
				buf.writeIdentifier(tag.getKey().location());
				this.attachment.streamCodec().encode(buf, tag.getValue());
			}
		}

		void apply() {
			this.attachment.setDataValues(this.values);
		}
	}
}
