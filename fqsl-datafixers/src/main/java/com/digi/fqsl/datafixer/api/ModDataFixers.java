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
package com.digi.fqsl.datafixer.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.serialization.Dynamic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixers;

import com.digi.fqsl.datafixer.impl.ModDataFixersImpl;

public final class ModDataFixers {
	private ModDataFixers() {
	}

	public static void registerFixer(String modId, int currentVersion, DataFixer fixer) {
		ModDataFixersImpl.register(modId, currentVersion, fixer);
	}

	public static Schema createBaseSchema(DataFixerBuilder builder) {
		return createBaseSchema(builder, List.of());
	}

	public static Schema createBaseSchema(DataFixerBuilder builder, Collection<Identifier> entities) {
		Schema vanilla = DataFixers.getDataFixer().getSchema(DataFixUtils.makeKey(ModDataFixersImpl.currentVanillaVersion()));
		List<String> entityIds = entities.stream().map(Identifier::toString).toList();
		return builder.addSchema(0, (version, parent) -> new Schema(version, vanilla) {
			@Override
			public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
				Map<String, Supplier<TypeTemplate>> types = super.registerEntities(schema);
				entityIds.forEach(id -> schema.registerSimple(types, id));
				return types;
			}
		});
	}

	public static int getModDataVersion(CompoundTag tag, String modId) {
		return ModDataFixersImpl.storedVersion(new Dynamic<>(NbtOps.INSTANCE, tag), modId);
	}
}
