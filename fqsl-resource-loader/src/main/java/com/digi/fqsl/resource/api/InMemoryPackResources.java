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
package com.digi.fqsl.resource.api;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import org.jspecify.annotations.Nullable;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.AbstractPackMetadataResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;

public class InMemoryPackResources implements PackResources {
	private static final Gson GSON = new Gson();

	private final PackLocationInfo location;
	private final PackType type;
	private final Map<Identifier, byte[]> resources = new ConcurrentHashMap<>();
	private final Map<String, byte[]> rootResources = new ConcurrentHashMap<>();

	public InMemoryPackResources(PackLocationInfo location, PackType type) {
		this.location = Objects.requireNonNull(location, "location");
		this.type = Objects.requireNonNull(type, "type");
	}

	public PackType packType() {
		return this.type;
	}

	public void putBytes(Identifier id, byte[] bytes) {
		this.resources.put(Objects.requireNonNull(id, "id"), bytes.clone());
	}

	public void putText(Identifier id, String text) {
		this.putBytes(id, text.getBytes(StandardCharsets.UTF_8));
	}

	public void putJson(Identifier id, JsonElement json) {
		this.putText(id, GSON.toJson(json));
	}

	public void putRoot(String path, byte[] bytes) {
		this.rootResources.put(Objects.requireNonNull(path, "path"), bytes.clone());
	}

	public void remove(Identifier id) {
		this.resources.remove(id);
	}

	public void clear() {
		this.resources.clear();
		this.rootResources.clear();
	}

	@Override
	public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
		return type == this.type ? supplier(this.resources.get(location)) : null;
	}

	@Override
	public void listResources(PackType type, String namespace, String directory, ResourceOutput output) {
		if (type != this.type) {
			return;
		}

		String prefix = directory + "/";
		this.resources.forEach((id, bytes) -> {
			if (id.getNamespace().equals(namespace) && id.getPath().startsWith(prefix)) {
				output.accept(id, supplier(bytes));
			}
		});
	}

	@Override
	public Set<String> getNamespaces(PackType type) {
		return type == this.type ? this.resources.keySet().stream().map(Identifier::getNamespace).collect(Collectors.toUnmodifiableSet()) : Set.of();
	}

	@Override
	public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
		return supplier(this.rootResources.get(String.join("/", path)));
	}

	@Override
	public <T> @Nullable T getMetadataSection(MetadataSectionType<T> type) throws IOException {
		// Read every time, because pack.mcmeta can change between reloads.
		return AbstractPackMetadataResources.loadMetadata(this).getSection(type).orElse(null);
	}

	@Override
	public PackLocationInfo location() {
		return this.location;
	}

	@Override
	public void close() {
	}

	private static @Nullable IoSupplier<InputStream> supplier(byte @Nullable [] bytes) {
		return bytes != null ? () -> new ByteArrayInputStream(bytes) : null;
	}
}
