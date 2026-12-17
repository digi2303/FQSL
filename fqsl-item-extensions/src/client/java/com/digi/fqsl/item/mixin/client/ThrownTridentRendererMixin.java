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
package com.digi.fqsl.item.mixin.client;

import java.util.Map;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownTridentRenderer;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;

import com.digi.fqsl.item.api.client.ThrownTridentAppearance;
import com.digi.fqsl.item.impl.client.ThrownTridentAppearances;

@Mixin(ThrownTridentRenderer.class)
abstract class ThrownTridentRendererMixin {
	@Unique
	private Map<ModelLayerLocation, TridentModel> appearanceModels = Map.of();

	@Inject(method = "<init>", at = @At("TAIL"))
	private void bakeAppearanceModels(EntityRendererProvider.Context context, CallbackInfo ci) {
		this.appearanceModels = ThrownTridentAppearances.bakeModels(context);
	}

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/projectile/arrow/ThrownTrident;Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;F)V", at = @At("TAIL"))
	private void extractAppearance(ThrownTrident entity, ThrownTridentRenderState state, float partialTicks, CallbackInfo ci) {
		state.setData(ThrownTridentAppearances.APPEARANCE, ThrownTridentAppearance.get(entity.getWeaponItem().getItem()));
	}

	@ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/ThrownTridentRenderer;model:Lnet/minecraft/client/model/object/projectile/TridentModel;", opcode = Opcodes.GETFIELD))
	private TridentModel useAppearanceModel(TridentModel model, @Local(argsOnly = true) ThrownTridentRenderState state) {
		return this.appearanceModels.getOrDefault(appearance(state).model(), model);
	}

	@ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/ThrownTridentRenderer;TRIDENT_LOCATION:Lnet/minecraft/resources/Identifier;", opcode = Opcodes.GETSTATIC))
	private Identifier useAppearanceTexture(Identifier texture, @Local(argsOnly = true) ThrownTridentRenderState state) {
		return appearance(state).texture();
	}

	@Unique
	private static ThrownTridentAppearance appearance(ThrownTridentRenderState state) {
		return state.getDataOrDefault(ThrownTridentAppearances.APPEARANCE, ThrownTridentAppearance.DEFAULT);
	}
}
