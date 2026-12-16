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
package com.digi.fqsl.surface.api;

import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import com.digi.fqsl.base.impl.Fqsl;

public final class SurfaceRuleEvents {
	public static final Identifier REMOVE_PHASE = Fqsl.id("remove");

	public static final Event<OverworldModifier> MODIFY_OVERWORLD = create(OverworldModifier.class);
	public static final Event<NetherModifier> MODIFY_NETHER = create(NetherModifier.class);
	public static final Event<TheEndModifier> MODIFY_THE_END = create(TheEndModifier.class);
	public static final Event<GenericModifier> MODIFY_GENERIC = create(GenericModifier.class);

	private SurfaceRuleEvents() {
	}

	private static <T> Event<T> create(Class<T> type) {
		return EventFactory.createWithPhases(
				type,
				EventFactory.invoker(type, EventFactory.Behavior.INVOKE_ALL, EventFactory.ExceptionHandling.PROPAGATE),
				Event.DEFAULT_PHASE,
				REMOVE_PHASE
		);
	}

	@FunctionalInterface
	public interface OverworldModifier {
		void modifyOverworldRules(SurfaceRuleContext.Overworld context);
	}

	@FunctionalInterface
	public interface NetherModifier {
		void modifyNetherRules(SurfaceRuleContext.Nether context);
	}

	@FunctionalInterface
	public interface TheEndModifier {
		void modifyTheEndRules(SurfaceRuleContext.TheEnd context);
	}

	@FunctionalInterface
	public interface GenericModifier {
		void modifyGenericRules(SurfaceRuleContext context);
	}
}
