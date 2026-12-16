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
package com.digi.fqsl.datafixer.impl;

import java.util.Objects;
import java.util.Optional;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import org.jetbrains.annotations.ApiStatus;

import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

@ApiStatus.Internal
public abstract class BlockStateFix extends DataFix {
	private final String name;

	protected BlockStateFix(Schema outputSchema, String name) {
		super(outputSchema, false);
		this.name = name;
	}

	protected String fixBlockName(String block) {
		return block;
	}

	protected Dynamic<?> fixProperties(String block, Dynamic<?> properties) {
		return properties;
	}

	@Override
	protected TypeRewriteRule makeRule() {
		Type<Pair<String, String>> blockNameType = DSL.named(References.BLOCK_NAME.typeName(), NamespacedSchema.namespacedString());

		if (!Objects.equals(this.getInputSchema().getType(References.BLOCK_NAME), blockNameType)) {
			throw new IllegalStateException("The block_name type isn't what " + this.name + " expects");
		}

		return TypeRewriteRule.seq(
				this.fixTypeEverywhere(this.name + " for block_name", blockNameType, ops -> input -> input.mapSecond(this::fixBlockName)),
				this.fixTypeEverywhereTyped(this.name + " for block_state", this.getInputSchema().getType(References.BLOCK_STATE), input -> input.update(DSL.remainderFinder(), this::fixBlockState)),
				this.fixTypeEverywhereTyped(this.name + " for flat_block_state", this.getInputSchema().getType(References.FLAT_BLOCK_STATE), input -> input.update(DSL.remainderFinder(), this::fixFlatBlockState))
		);
	}

	private Dynamic<?> fixBlockState(Dynamic<?> state) {
		// Block states are saved as a plain block id when they're the default state, and as {id, properties} otherwise.
		Optional<String> plainName = state.asString().result();

		if (plainName.isPresent()) {
			return state.createString(this.fixBlockName(plainName.get()));
		}

		Optional<String> name = state.get("id").asString().result();

		if (name.isEmpty()) {
			return state;
		}

		String fixedName = this.fixBlockName(name.get());
		Dynamic<?> fixed = state.set("id", state.createString(fixedName));
		Optional<? extends Dynamic<?>> properties = state.get("properties").result();
		return properties.isPresent() ? fixed.set("properties", this.fixProperties(fixedName, properties.get())) : fixed;
	}

	private <T> Dynamic<T> fixFlatBlockState(Dynamic<T> state) {
		return state.asString().result().map(string -> state.createString(this.fixFlatBlockState(string))).orElse(state);
	}

	private String fixFlatBlockState(String state) {
		int nameEnd = state.length();
		int propertiesStart = state.indexOf('[');
		int nbtStart = state.indexOf('{');

		if (propertiesStart > 0) {
			nameEnd = propertiesStart;
		}

		if (nbtStart > 0) {
			nameEnd = Math.min(nameEnd, nbtStart);
		}

		return this.fixBlockName(state.substring(0, nameEnd)) + state.substring(nameEnd);
	}
}
