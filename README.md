# Hi-Res Screenshots

A client-side Fabric mod for Minecraft 26.3 that takes screenshots at any resolution, independent of your window size.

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

- Minecraft 26.3
- Fabric Loader 0.20.1+
- Fabric API
- Java 25

## Building

```bash
./gradlew build
```

The jar is written to `build/libs/`.

## Licence

GPL-3.0-or-later. See [LICENSE](LICENSE).
