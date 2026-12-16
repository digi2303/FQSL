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
package com.digi.fqsl.multipart.api;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractEntityPart<E extends Entity> extends Entity implements EntityPart<E> {
	private final E owner;
	private EntityDimensions partDimensions;
	private float widthScale = 1.0F;
	private float heightScale = 1.0F;
	private Vec3 relativePosition = Vec3.ZERO;
	private Vec3 pivot = Vec3.ZERO;

	protected AbstractEntityPart(E owner, float width, float height) {
		super(owner.getType(), owner.level());
		this.owner = owner;
		this.partDimensions = EntityDimensions.scalable(width, height);
		this.refreshDimensions();
	}

	@Override
	public E getOwner() {
		return this.owner;
	}

	public void setDimensions(float width, float height) {
		this.partDimensions = EntityDimensions.scalable(width, height);
		this.refreshDimensions();
	}

	public void scale(float width, float height) {
		this.widthScale = width;
		this.heightScale = height;
		this.refreshDimensions();
	}

	public void scale(float scale) {
		this.scale(scale, scale);
	}

	public Vec3 getRelativePosition() {
		return this.relativePosition;
	}

	public void setRelativePosition(Vec3 relativePosition) {
		this.relativePosition = relativePosition;
	}

	public Vec3 getAbsolutePosition() {
		return this.owner.position().add(this.relativePosition);
	}

	public Vec3 getPivot() {
		return this.pivot;
	}

	public void setPivot(Vec3 pivot) {
		this.pivot = pivot;
	}

	public Vec3 getAbsolutePivot() {
		return this.owner.position().add(this.pivot);
	}

	public void move() {
		this.move(Vec3.ZERO);
	}

	public void move(Vec3 offset) {
		this.setOldPos();
		this.setPos(this.getAbsolutePosition().add(offset));
	}

	public void rotate(float xRot, float yRot, boolean degrees) {
		float factor = degrees ? (float) (Math.PI / 180.0) : 1.0F;
		Vec3 pivot = this.getAbsolutePivot();
		Vec3 rotated = this.getAbsolutePosition().subtract(pivot).xRot(-xRot * factor).yRot(-yRot * factor);
		this.move(pivot.add(rotated).subtract(this.getAbsolutePosition()));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}

	@Override
	public boolean isPickable() {
		return true;
	}

	@Override
	public @Nullable ItemStack getPickResult() {
		return this.owner.getPickResult();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return !this.isInvulnerableToBase(source) && this.owner.hurtServer(level, source, damage);
	}

	@Override
	public Entity getGraphRoot() {
		return this.owner.getGraphRoot();
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
		throw new UnsupportedOperationException("Entity parts are sent as part of their owner");
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		return this.partDimensions.scale(this.widthScale, this.heightScale);
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}
}
