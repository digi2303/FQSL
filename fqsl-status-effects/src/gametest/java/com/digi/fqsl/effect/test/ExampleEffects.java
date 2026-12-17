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
package com.digi.fqsl.effect.test;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;

import com.digi.fqsl.effect.api.EffectRemoval;
import com.digi.fqsl.effect.api.EffectRemovalReason;

public final class ExampleEffects implements ModInitializer {
	public static final Identifier STUBBORN_SPEED = Identifier.fromNamespaceAndPath("example", "stubborn_speed");
	public static final Holder<MobEffect> STUBBORN = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath("example", "stubborn"),
			new StubbornEffect().addAttributeModifier(Attributes.MOVEMENT_SPEED, STUBBORN_SPEED, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	public static final Map<UUID, Map<Holder<MobEffect>, EffectRemovalReason>> REMOVALS = new ConcurrentHashMap<>();

	@Override
	public void onInitialize() {
		ServerMobEffectEvents.AFTER_REMOVE.register((effect, entity, context) -> {
			EffectRemovalReason reason = EffectRemoval.currentReason();
			REMOVALS.computeIfAbsent(entity.getUUID(), uuid -> new ConcurrentHashMap<>()).put(effect.getEffect(), reason);
		});
	}
}
