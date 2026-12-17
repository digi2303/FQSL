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
package com.digi.fqsl.clienttag.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;

import com.digi.fqsl.clienttag.impl.client.ClientTagKeysImpl;

@Mixin(Holder.Reference.class)
abstract class HolderReferenceMixin<T> {
	// Called on every tag check in the game, so it must not allocate for tags that aren't marked.
	@ModifyReturnValue(method = "is(Lnet/minecraft/tags/TagKey;)Z", at = @At("RETURN"))
	private boolean useClientTags(boolean synced, @Local(argsOnly = true) TagKey<T> tag) {
		return ClientTagKeysImpl.is((Holder.Reference<T>) (Object) this, tag, synced);
	}
}
