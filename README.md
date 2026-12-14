# Hi-Res Screenshots

A client-side Fabric mod for Minecraft 1.21.11 through 26.4 that takes screenshots at any resolution, independent of your window size.

The world is rendered off-screen at the size you ask for, so the HUD, hotbar and chat are never in the picture.

## Usage

| Command | What it does |
| --- | --- |
| `/hiresshot <width> <height> [supersampling]` | Take a screenshot at that size |
| `/hiresshot` | Take a screenshot at the default size |
| `/hiresshot default <width> <height> [supersampling]` | Set the default size (used by the key) |
| `/hiresshot default` | Show the default size |
| `/hiresshot max` | Show the largest size your GPU can render |

**F9** (rebindable under *Controls → Hi-Res Screenshots*) takes a screenshot at the default size (3840×2160 out of the box).

`supersampling` (1–8) renders at N× the size and averages it down, for smoother edges. The rendered size (size × supersampling) can't exceed your GPU's maximum texture size per side, usually 16384 or 32768.

Screenshots are saved to the normal `screenshots` folder. The default size is stored in `config/hires-screenshots.properties`.

## Requirements

- Minecraft 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3 or 26.4 (one jar each)
- Fabric Loader 0.20.1+
- Fabric API
- Java 21 (1.21.11) or 25 (26.x)

## Building

Needs Java 25 to run Gradle. [Stonecutter](https://stonecutter.kikugie.dev/) builds one jar per Minecraft version:

```bash
./gradlew build
```

The jars are written to `versions/<minecraft>/build/libs/`. Version-specific code is marked with `//? if >=26.2 {` comments; the Fabric API version for each Minecraft version is in `stonecutter.properties.toml`. Every merge to `main` publishes a release with all jars and `builds.json`.

## Licence

GPL-3.0-or-later. See [LICENSE](LICENSE).
