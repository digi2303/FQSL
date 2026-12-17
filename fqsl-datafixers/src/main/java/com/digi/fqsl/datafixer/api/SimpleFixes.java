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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;

import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.fixes.ItemRenameFix;
import net.minecraft.util.datafix.fixes.NamespacedTypeRenameFix;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.fixes.SimplestEntityRenameFix;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

import com.digi.fqsl.datafixer.impl.BlockStateFix;

public final class SimpleFixes {
	private SimpleFixes() {
	}

	public static void addBlockRenameFix(DataFixerBuilder builder, String name, Map<Identifier, Identifier> renames, Schema schema) {
		UnaryOperator<String> renamer = renamer(renames);
		builder.addFixer(new BlockStateFix(schema, name) {
			@Override
			protected String fixBlockName(String block) {
				return renamer.apply(block);
			}
		});
	}

	public static void addItemRenameFix(DataFixerBuilder builder, String name, Map<Identifier, Identifier> renames, Schema schema) {
		builder.addFixer(ItemRenameFix.create(schema, name, renamer(renames)));
	}

	public static void addBiomeRenameFix(DataFixerBuilder builder, String name, Map<Identifier, Identifier> renames, Schema schema) {
		builder.addFixer(new NamespacedTypeRenameFix(schema, name, References.BIOME, renamer(renames)));
	}

	public static void addEntityRenameFix(DataFixerBuilder builder, String name, Map<Identifier, Identifier> renames, Schema schema) {
		Set<?> knownEntities = schema.findChoiceType(References.ENTITY).types().keySet();

		renames.forEach((from, to) -> {
			for (Identifier entity : List.of(from, to)) {
				if (!knownEntities.contains(entity.toString())) {
					throw new IllegalArgumentException("Can't add " + name + ": the schema doesn't know the entity " + entity + ". Pass every entity id your mod has used to ModDataFixers.createBaseSchema.");
				}
			}
		});

		UnaryOperator<String> renamer = renamer(renames);
		builder.addFixer(new SimplestEntityRenameFix(name, schema, false) {
			@Override
			protected String rename(String entity) {
				return renamer.apply(entity);
			}
		});
	}

	public static void addBlockPropertyRenameFix(DataFixerBuilder builder, String name, Identifier block, String oldProperty, String newProperty, Schema schema) {
		String blockName = block.toString();
		builder.addFixer(new BlockStateFix(schema, name) {
			@Override
			protected Dynamic<?> fixProperties(String state, Dynamic<?> properties) {
				Optional<? extends Dynamic<?>> value = properties.get(oldProperty).result();

				if (!state.equals(blockName) || value.isEmpty()) {
					return properties;
				}

				return properties.remove(oldProperty).set(newProperty, value.get());
			}
		});
	}

	private static UnaryOperator<String> renamer(Map<Identifier, Identifier> renames) {
		Map<String, String> names = new HashMap<>();
		renames.forEach((from, to) -> names.put(from.toString(), to.toString()));
		return name -> names.getOrDefault(NamespacedSchema.ensureNamespaced(name), name);
	}
}
