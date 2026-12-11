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

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Default size used by the key binding, stored in config/hires-screenshots.properties. */
public final class Config {
	private static final Logger LOGGER = LoggerFactory.getLogger("hires-screenshots");
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hires-screenshots.properties");

	public static int width = 3840;
	public static int height = 2160;
	public static int samples = 1;

	private Config() {}

	public static void load() {
		if (!Files.exists(FILE)) {
			save();
			return;
		}
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(FILE)) {
			p.load(r);
			width = Integer.parseInt(p.getProperty("width", String.valueOf(width)).trim());
			height = Integer.parseInt(p.getProperty("height", String.valueOf(height)).trim());
			samples = Integer.parseInt(p.getProperty("samples", String.valueOf(samples)).trim());
		} catch (IOException | NumberFormatException e) {
			LOGGER.warn("Couldn't read {}, using defaults", FILE, e);
		}
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("width", String.valueOf(width));
		p.setProperty("height", String.valueOf(height));
		p.setProperty("samples", String.valueOf(samples));
		try (Writer w = Files.newBufferedWriter(FILE)) {
			p.store(w, "Hi-Res Screenshots: size used by the key binding. samples = supersampling factor (1 = off)");
		} catch (IOException e) {
			LOGGER.warn("Couldn't write {}", FILE, e);
		}
	}
}
