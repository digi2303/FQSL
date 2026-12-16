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
package com.digi.fqsl.command.test;

import org.jspecify.annotations.Nullable;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import com.digi.fqsl.command.api.EnumArgument;

public final class ExampleCommands implements ModInitializer {
	public static volatile @Nullable DyeColor lastPaint;
	public static volatile @Nullable Mood lastMood;
	public static volatile int lastLevel;

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
			dispatcher.register(Commands.literal("paint")
					.then(Commands.argument("color", EnumArgument.enumArgument(DyeColor.class))
							.executes(context -> {
								DyeColor color = EnumArgument.getEnum(context, "color", DyeColor.class);
								lastPaint = color;
								context.getSource().sendSuccess(() -> Component.literal("Painted it " + color.getSerializedName()), false);
								return 1;
							})));

			dispatcher.register(Commands.literal("mood")
					.then(Commands.argument("mood", EnumArgument.enumArgument(Mood.class))
							.executes(context -> {
								lastMood = EnumArgument.getEnum(context, "mood", Mood.class);
								return 1;
							})));

			dispatcher.register(Commands.literal("level")
					.then(Commands.argument("level", new RomanNumeralArgument().toBrigadier())
							.executes(context -> {
								lastLevel = context.getArgument("level", Integer.class);
								return 1;
							})));
		});
	}

	public enum Mood {
		HAPPY,
		GRUMPY
	}
}
