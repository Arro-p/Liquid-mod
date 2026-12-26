# Liquid 1.0.0

A client-side Fabric performance settings mod for Minecraft Java Edition 26.4.1. Liquid is designed to run alongside Sodium. It leaves Sodium's chunk renderer alone.

## Install

1. Install Fabric Loader for Minecraft 26.4.1 from https://fabricmc.net/use/installer/
2. Download Fabric API for 26.4.1 from https://modrinth.com/mod/fabric-api
3. Put the Liquid JAR and Fabric API JAR in the instance's `mods` folder.
4. For Sodium, add the Fabric build listed for 26.4.1 from https://modrinth.com/mod/sodium
5. Launch the Fabric profile and enter a world. Type `/liquid` in chat to open the settings.

Java 25 is required. The Minecraft launcher normally supplies a suitable runtime.

## Settings

- Quality, Balanced, and Performance presets change cloud quality, smooth lighting, biome blending, entity distance, particles, and Liquid's cosmetic particle budget.
- Individual controls adjust clouds, smooth lighting, entity distance, and the budget.
- More settings includes biome blending, particles, FPS limit, VSync, render distance, and simulation distance.
- Liquid can limit rain, splash, snowflake, ash, and cloud particles per client tick. Turning weather particles off also hides splash particles used by some in-game effects.
- Presets and individual controls save changes to Minecraft's normal options. Adjust those options in Minecraft's Video Settings to undo them. Render distance changes may trigger chunk rebuilding. Servers can limit distances.
- Liquid's own settings are saved in `config/liquid.properties`.

## Build

Install a Java 25 JDK. Open PowerShell in this folder and run

```powershell
.\gradlew.bat build
```

The distributable JAR is in `build/libs`. Use `liquid-1.0.0.jar`, not the sources JAR. The wrapper downloads Gradle and dependencies on the first build.

## Scope

This initial release focuses on performance controls and a selective cosmetic particle budget. It does not implement OptiFine's shader or resource-pack features. The project compiles successfully. In-game compatibility and FPS improvements have not yet been benchmarked.

