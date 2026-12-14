# AGENTS.md — Vorn-MC/mod-template

Multiloader mod template for Vorn-MC, written in Kotlin with Kotlin DSL and a Gradle version catalog. It targets Fabric, Forge, NeoForge and Horizon.

## Organisation-wide instructions

Read [Vorn-MC/.github/AGENTS.md](https://github.com/Vorn-MC/.github/blob/main/AGENTS.md) first. The shared rules apply here, especially:

- English only in code, comments, commit messages and documentation.
- Small, focused commits.
- Push the working branch after every commit so CI runs early.
- Never push directly to `main`; open the pull request early so each push triggers CI.

This file only adds repository-specific details.

## Layout

| Path | Purpose |
| --- | --- |
| `core/` | Shared Kotlin code and unit tests |
| `fabric/` | Fabric entrypoint, mixins and resources |
| `neoforge/` | NeoForge entrypoint, mixins and resources |
| `forge/` | Forge entrypoint, mixins and resources |
| `horizon/` | Rust port scaffold |
| `gradle/libs.versions.toml` | Dependency and plugin versions |
| `.github/workflows/build.yml` | Build and metadata lint callers |
| `.github/workflows/release.yml` | Tag-driven release caller |

## Build and check

```bash
./gradlew :core:check :fabric:build :neoforge:build :forge:build
cargo fmt --manifest-path horizon/Cargo.toml -- --check
cargo clippy --locked --manifest-path horizon/Cargo.toml --all-targets -- -D warnings
cargo test --locked --manifest-path horizon/Cargo.toml
```

`check` runs Detekt and `verifyJar`. `verifyJar` fails when a loader jar is missing the core classes or, on Forge and NeoForge, the shaded Kotlin stdlib.

## Rules

- Keep `gradle.properties` and `gradle/libs.versions.toml` in sync with the supported Minecraft and loader versions.
- Keep the mod ID and data namespace `examplemod` unless a migration is planned.
- Keep the mixin package in `examplemod.mixins.json` aligned with the mod package.
- Do not commit `build/`, `run/`, `run-*/`, `.gradle/`, `.kotlin/` or IDE files.
