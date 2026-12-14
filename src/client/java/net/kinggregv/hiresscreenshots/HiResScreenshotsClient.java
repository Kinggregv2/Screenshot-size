/*
 * Hi-Res Screenshots - take Minecraft screenshots at any resolution.
 * Copyright (C) 2026 Kinggregv2
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package net.kinggregv.hiresscreenshots;

//? if >=26.1 {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else {
/*import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
*///?}

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class HiResScreenshotsClient implements ClientModInitializer {
	private static final int MAX = 1 << 16;

	/** Pending request {width, height, samples}; run at the end of the client tick, outside command handling. */
	private static int[] pending;

	@Override
	public void onInitializeClient() {
		Config.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hiresscreenshots", "main"));
		KeyMapping mapping = new KeyMapping("key.hiresscreenshots.capture", InputConstants.KEY_F9, category);
		//? if >=26.1 {
		KeyMapping key = KeyMappingHelper.registerKeyMapping(mapping);
		//?} else {
		/*KeyMapping key = KeyBindingHelper.registerKeyBinding(mapping);
		*///?}

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (key.consumeClick()) {
				pending = new int[] {Config.width, Config.height, Config.samples};
			}
			if (pending != null) {
				int[] r = pending;
				pending = null;
				HiResCapture.capture(mc, r[0], r[1], r[2]);
			}
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> dispatcher.register(
			sized(literal("hiresshot").executes(ctx -> queue(ctx, Config.width, Config.height, Config.samples)),
				(ctx, w, h, s) -> queue(ctx, w, h, s))
				.then(sized(literal("default").executes(HiResScreenshotsClient::showDefault),
					HiResScreenshotsClient::setDefault))
				.then(literal("max").executes(ctx -> {
					ctx.getSource().sendFeedback(Component.translatable("hiresscreenshots.max", HiResCapture.maxTextureSize()));
					return 1;
				}))));
	}

	private interface SizedCommand {
		int run(CommandContext<FabricClientCommandSource> ctx, int width, int height, int samples);
	}

	/** Adds "<width> <height> [samples]" arguments under the given node. */
	private static <T extends ArgumentBuilder<FabricClientCommandSource, T>> T sized(T node, SizedCommand cmd) {
		return node.then(argument("width", IntegerArgumentType.integer(1, MAX))
			.then(argument("height", IntegerArgumentType.integer(1, MAX))
				.executes(ctx -> cmd.run(ctx, IntegerArgumentType.getInteger(ctx, "width"), IntegerArgumentType.getInteger(ctx, "height"), 1))
				.then(argument("samples", IntegerArgumentType.integer(1, HiResCapture.MAX_SAMPLES))
					.executes(ctx -> cmd.run(ctx, IntegerArgumentType.getInteger(ctx, "width"), IntegerArgumentType.getInteger(ctx, "height"),
						IntegerArgumentType.getInteger(ctx, "samples"))))));
	}

	private static int queue(CommandContext<FabricClientCommandSource> ctx, int width, int height, int samples) {
		Component error = HiResCapture.validate(width, height, samples);
		if (error != null) {
			ctx.getSource().sendError(error);
			return 0;
		}
		ctx.getSource().sendFeedback(Component.translatable("hiresscreenshots.taking", width, height, samples));
		pending = new int[] {width, height, samples};
		return 1;
	}

	private static int setDefault(CommandContext<FabricClientCommandSource> ctx, int width, int height, int samples) {
		Component error = HiResCapture.validate(width, height, samples);
		if (error != null) {
			ctx.getSource().sendError(error);
			return 0;
		}
		Config.width = width;
		Config.height = height;
		Config.samples = samples;
		Config.save();
		return showDefault(ctx);
	}

	private static int showDefault(CommandContext<FabricClientCommandSource> ctx) {
		ctx.getSource().sendFeedback(Component.translatable("hiresscreenshots.default", Config.width, Config.height, Config.samples));
		return 1;
	}
}
