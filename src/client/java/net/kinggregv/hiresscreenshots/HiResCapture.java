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

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Renders one frame of the world at an arbitrary size and saves it to the screenshots folder. */
public final class HiResCapture {
	private static final Logger LOGGER = LoggerFactory.getLogger("hires-screenshots");
	public static final int MAX_SAMPLES = 8;

	private HiResCapture() {}

	public static int maxTextureSize() {
		//? if >=26.2 {
		return RenderSystem.getDevice().getDeviceInfo().limits().maxTextureSize();
		//?} else {
		/*return RenderSystem.getDevice().getMaxTextureSize();
		*///?}
	}

	/** Returns an error message, or null if the request can be rendered. */
	public static Component validate(int width, int height, int samples) {
		if (width < 1 || height < 1) {
			return Component.translatable("hiresscreenshots.error.size");
		}
		if (samples < 1 || samples > MAX_SAMPLES) {
			return Component.translatable("hiresscreenshots.error.samples", MAX_SAMPLES);
		}
		int max = maxTextureSize();
		if ((long) width * samples > max || (long) height * samples > max) {
			return Component.translatable("hiresscreenshots.error.too_big", width * samples, height * samples, max);
		}
		return null;
	}

	private static void chat(Minecraft mc, Component message) {
		//? if >=26.2 {
		mc.showDebugChat(message);
		//?} else if >=26.1 {
		/*mc.gui.getChat().addClientSystemMessage(message);
		*///?} else {
		/*mc.gui.getChat().addMessage(message);
		*///?}
	}

	public static void capture(Minecraft mc, int width, int height, int samples) {
		Component error = mc.level == null ? Component.translatable("hiresscreenshots.error.no_world") : validate(width, height, samples);
		if (error != null) {
			chat(mc, error);
			return;
		}

		Window window = mc.getWindow();
		GameRenderer renderer = mc.gameRenderer;
		int oldWidth = window.getWidth();
		int oldHeight = window.getHeight();
		int renderWidth = width * samples;
		int renderHeight = height * samples;

		try {
			window.setWidth(renderWidth);
			window.setHeight(renderHeight);
			renderer.resize(renderWidth, renderHeight);
			renderer.setRenderBlockOutline(false);

			//? if >=26.3 {
			renderer.update(mc.getDeltaTracker());
			renderer.extract(mc.getDeltaTracker(), true);
			renderer.renderLevel();
			//?} else if >=26.2 {
			/*renderer.update(mc.getDeltaTracker());
			renderer.extract(mc.getDeltaTracker(), true);
			renderer.renderLevel(mc.getDeltaTracker());
			*///?} else if >=26.1 {
			/*renderer.update(mc.getDeltaTracker(), true);
			renderer.extract(mc.getDeltaTracker(), true);
			renderer.renderLevel(mc.getDeltaTracker());
			*///?} else {
			/*renderer.updateCamera(mc.getDeltaTracker());
			renderer.renderLevel(mc.getDeltaTracker());
			*///?}

			//? if >=26.2 {
			var target = renderer.mainRenderTarget();
			//?} else {
			/*var target = mc.getMainRenderTarget();
			*///?}
			Screenshot.grab(mc.gameDirectory, null, target, samples,
				message -> mc.execute(() -> chat(mc, message)));
		} catch (Exception e) {
			LOGGER.error("Hi-res screenshot failed", e);
			chat(mc, Component.translatable("screenshot.failure", e.getMessage()));
		} finally {
			renderer.setRenderBlockOutline(true);
			window.setWidth(oldWidth);
			window.setHeight(oldHeight);
			renderer.resize(oldWidth, oldHeight);
		}
	}
}
