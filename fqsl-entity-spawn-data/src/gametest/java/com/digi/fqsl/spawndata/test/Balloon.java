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
package com.digi.fqsl.spawndata.test;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.digi.fqsl.spawndata.api.ExtendedSpawnDataEntity;

public class Balloon extends PathfinderMob implements ExtendedSpawnDataEntity {
	public static final int DEFAULT_COLOR = 0xFFFFFF;

	private int color = DEFAULT_COLOR;
	private ItemStack cargo = ItemStack.EMPTY;
	private int colorOnFirstTick = -1;

	public Balloon(EntityType<? extends Balloon> type, Level level) {
		super(type, level);
	}

	@Override
	public void writeAdditionalSpawnData(RegistryFriendlyByteBuf buffer) {
		buffer.writeInt(this.color);
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, this.cargo);
	}

	@Override
	public void readAdditionalSpawnData(RegistryFriendlyByteBuf buffer) {
		this.color = buffer.readInt();
		this.cargo = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
	}

	@Override
	public void tick() {
		if (this.colorOnFirstTick == -1) {
			this.colorOnFirstTick = this.color;
		}

		super.tick();
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("color", this.color);
		output.store("cargo", ItemStack.OPTIONAL_CODEC, this.cargo);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.color = input.getIntOr("color", DEFAULT_COLOR);
		this.cargo = input.read("cargo", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
	}

	public int color() {
		return this.color;
	}

	public void setColor(int color) {
		this.color = color;
	}

	public ItemStack cargo() {
		return this.cargo;
	}

	public void setCargo(ItemStack cargo) {
		this.cargo = cargo;
	}

	public int colorOnFirstTick() {
		return this.colorOnFirstTick;
	}
}
