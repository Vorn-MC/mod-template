# Vorn-MC Fabric mod template

[![Loaders](https://img.shields.io/badge/Loaders-Fabric-orange.svg?style=for-the-badge)](#version-support)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.1.2-3C8527.svg?style=for-the-badge)](#version-support)
[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=for-the-badge)](LICENSE)

A minimal Fabric mod template for Vorn-MC. It uses Kotlin, Kotlin DSL, a Gradle version catalog and the organisation's reusable CI workflows.

## Using this template

1. Create a repository from this template.
2. Replace `examplemod` with the mod ID and `dev.vornmc.examplemod` with `dev.vornmc.<modid>`.
3. Rename `Example Mod` and update `fabric.mod.json`, `README.md`, `AGENTS.md` and `CHANGELOG.md`.
4. Update `gradle.properties` and `gradle/libs.versions.toml`.
5. Add the mod to `Vorn-MC/.github` and `Vorn-MC/wikis`.

## Version Support

| Minecraft | Fabric |
| :--- | :---: |
| 26.1.2 | Yes |

## Build

```bash
./gradlew build
./gradlew test
```

The jar is written to `build/libs/`.

## Layout

```text
src/main/kotlin/dev/vornmc/examplemod/   mod sources
src/main/resources/fabric.mod.json       mod metadata
src/test/kotlin/dev/vornmc/examplemod/   unit tests
```

## Licence

MIT. See [LICENSE](LICENSE).
