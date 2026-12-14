# Vorn-MC multiloader mod template

[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%2B%20Forge%20%2B%20NeoForge%20%2B%20Horizon-orange.svg?style=for-the-badge)](#version-support)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.3-3C8527.svg?style=for-the-badge)](#version-support)
[![Build](https://github.com/Vorn-MC/mod-template/actions/workflows/build.yml/badge.svg)](https://github.com/Vorn-MC/mod-template/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=for-the-badge)](LICENSE)

A multiloader mod template for Vorn-MC. It uses a shared Kotlin `core`, one module per loader, a Gradle version catalog, mixin scaffolding, default assets and the organisation's reusable CI workflows.

| Tool | Version |
| :--- | :--- |
| Java | 25 |
| Kotlin | 2.5.0 |
| Gradle | 9.9.4 |
| Detekt | 2.0.0-alpha.8 |
| Rust | stable |

## Using this template

1. Create a repository from this template.
2. Replace `examplemod` with the mod ID and `dev.vornmc.examplemod` with `dev.vornmc.<modid>`.
3. Rename `Example Mod` and update the loader metadata files, `README.md`, `AGENTS.md` and `CHANGELOG.md`.
4. Update `settings.gradle.kts` (`rootProject.name`), `gradle.properties` and `gradle/libs.versions.toml`.
5. Replace `assets/examplemod/icon.png` and `assets/examplemod/lang/en_us.json`.
6. Rename the mixin package in each `examplemod.mixins.json` and list new mixin classes there.
7. Add the mod to `Vorn-MC/.github` and `Vorn-MC/wikis`.

## Modules

| Path | Purpose |
| --- | --- |
| `core/` | Loader-agnostic Kotlin code and unit tests |
| `fabric/` | Fabric entrypoint, mixins and resources |
| `neoforge/` | NeoForge entrypoint, mixins and resources |
| `forge/` | Forge entrypoint, mixins and resources |
| `horizon/` | Rust port scaffold |

## Version Support

| Minecraft | Fabric | Forge | NeoForge | Horizon |
| :--- | :---: | :---: | :---: | :---: |
| 26.3 | Yes | Yes | Yes | Scaffold |

## Build

```bash
./gradlew :core:check :fabric:build :neoforge:build :forge:build
cargo test --manifest-path horizon/Cargo.toml
```

All modules request a Java 25 toolchain, and the foojay resolver downloads it when the machine has no JDK 25.

`check` runs Detekt and `verifyJar`. Detekt reports style and correctness issues in every Kotlin module. `verifyJar` fails when the shipped jar is missing the core classes or, on Forge and NeoForge, the shaded Kotlin standard library.

The jars are written to each module's `build/libs/` directory as `examplemod-<version>+<minecraft>-<loader>.jar`, with a matching `-sources` jar. The core jar is `examplemod-core-<version>.jar`.

## Mixins

Every loader ships an `examplemod.mixins.json` with an empty mixin list. Fabric registers it in `fabric.mod.json`, NeoForge in `neoforge.mods.toml`, and Forge through the `MixinConfigs` manifest attribute. Add a mixin class to `dev.vornmc.examplemod.mixin` and list it in the matching config.

The configs use `compatibilityLevel = JAVA_21`, which is the highest level Mixin 0.8.7 knows on Forge. Compile mixin classes for Java 21, or raise the level to `JAVA_25` after checking the Mixin version bundled by each loader. Fabric and NeoForge ship `sponge-mixin 0.17.5`, which supports `JAVA_25`; Forge 26.3 ships `org.spongepowered:mixin:0.8.7`.

Loom 1.19 no longer runs the Mixin annotation processor by default, so the Fabric module does not configure `loom.mixin`. Add `useLegacyMixinAp = true` and a `defaultRefmapName` if you need a generated refmap for Java mixins.

## Continuous integration

- `build.yml` runs the reusable Gradle build with Detekt, the Horizon format, Clippy and test checks, Gradle wrapper validation and the metadata lint.
- `release.yml` publishes a GitHub release for tags that start with `v`. Set the publish inputs to also upload to Modrinth or CurseForge.
- `dependabot.yml` updates Gradle, Cargo and GitHub Actions dependencies weekly. Fabric dependencies are ignored because Dependabot cannot reach `maven.fabricmc.net`; bump the loader, API, language and Loom versions with the Minecraft version.

## Licence

MIT. See [LICENSE](LICENSE).
