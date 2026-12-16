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
package com.digi.fqsl.blockentity.test;

import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.api.ModInitializer;

public final class ExampleBlockEntities implements ModInitializer {
	public static final Block COUNTER = block("counter", CounterBlockEntity::new);
	public static final BlockEntityType<CounterBlockEntity> COUNTER_TYPE = type("counter", CounterBlockEntity::new, COUNTER);
	public static final Block SILENT = block("silent", SilentBlockEntity::new);
	public static final BlockEntityType<SilentBlockEntity> SILENT_TYPE = type("silent", SilentBlockEntity::new, SILENT);

	private static Block block(String name, BlockEntityType.BlockEntitySupplier<?> factory) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("example", name));
		return Registry.register(BuiltInRegistries.BLOCK, key, new EntityBlockImpl(BlockBehaviour.Properties.of().setId(key), factory));
	}

	private static <T extends BlockEntity> BlockEntityType<T> type(String name, BlockEntityType.BlockEntitySupplier<T> factory, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath("example", name), new BlockEntityType<>(factory, Set.of(block)));
	}

	@Override
	public void onInitialize() {
	}

	private static final class EntityBlockImpl extends Block implements EntityBlock {
		private final BlockEntityType.BlockEntitySupplier<?> factory;

		private EntityBlockImpl(Properties properties, BlockEntityType.BlockEntitySupplier<?> factory) {
			super(properties);
			this.factory = factory;
		}

		@Override
		public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
			return this.factory.create(pos, state);
		}
	}
}
