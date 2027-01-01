# Project Aetheris: Living Atmosphere

Fabric **1.21.11** / Java **21** client-first visual mod built from the master prompt in
[`bassiens-mods/promt-`](https://github.com/bassiens-mods/promt-) (`read.me`, Versions 3.0 / Revision 20.0),
developed in this repository with GitHub Actions as the build pipeline.

> **Honest scope:** the prompt describes 3,800 numbered features (`F-001` → `F-3800`). This repository
> implements a compiling, unit-tested **Phase 1 + vertical slice**: deterministic moving weather
> fronts, AEROS-style CPU particle simulation, adaptive quality, frame benchmarking, accessibility
> precedence, a 20-definition data-driven Shader Forge, and Charter-enforced client integration.
> Full GLSL render-pass attachment, persona/cosmetic engines, and audio DSP are tracked in
> [`SCOPE.md`](SCOPE.md) as future phases, not stubbed as fake files.

## What works today

| System | Implementation | Spec reference |
|---|---|---|
| Deterministic storm fronts | `StormField`, `WeatherSampler`, `WindField`, typed `StormCellPayload` + optional server sync | F-085, F-383, F-657, F-1327..F-1330 |
| AEROS particle fallback | Structure-of-arrays `AerosPool` (hard cap, zero hot-path allocation, curl-noise advection, rain→steam) | §5, §25.2, §26 |
| Adaptive quality | `Preset` (POTATO..CINEMATIC), GPU autodetect, frame-time EMA degrade/upgrade ladder | §4, Phase 1 |
| Frame budget & bench | `FrameBudget` ring buffer + `GameRendererMixin` probe + `/aetheris bench <scene> [frames]` | F-1338, §21 |
| Accessibility | Photosensitivity flash cap ≤3/s, motion comfort zeroes camera banking, sanitized config | F-611, F-1334 |
| Shader Forge data | 20 validated shader definitions, 20 signature recipes, 6 GLSL sources, tweak-pack banned-keyword gate | Part 16, F-3762..F-3780 |
| Compatibility | `CompatibilityProbe` feature detection; Iris sky ownership arbitration; Sodium-safe chunk material policy | §23, F-1346 |
| Fair Play Charter | `AI_IMPLEMENTER_RULES.md`, `FORBIDDEN_CAPABILITIES.json`, CI static gate + mixin allowlist | F-2701..F-2718 |

## Build & verify

The GitHub Actions workflow [`.github/workflows/build.yml`](.github/workflows/build.yml) runs on every
push and PR: validates JSON data, enforces the Charter gate, checks GLSL with `glslangValidator`, then
runs `./gradlew build validateMixinNames` (compilation + JUnit + Mixin target validation) and uploads
the built jar.

```bash
./gradlew build validateMixinNames   # needs JDK 21 and Maven/Fabric access
python3 scripts/validate_data.py
python3 scripts/charter_gate.py
```

The built jar lands in `build/libs/aetheris-<version>.jar` (workflow artifact `aetheris-build`).
Use `workflow_dispatch` with `publish_draft` (or push a `v*` tag) to create a draft release.

## In-game use

- `F6` — toggle telemetry overlay (off by default; preserves vanilla readability)
- `F8` — open Aetheris settings (quality preset, auto quality, accessibility toggles)
- `/aetheris` — server status; `/aetheris storm` — read-only local storm cell report
- `/aetheris bench <storm_plains|caves|cherry_grove|deep_dark|nether_basalt|ocean_storm> [frames]`
  — client benchmark writing p50/p95/p99/peak to the log and chat
- `/aetheris config`, `/aetheris overlay`, `/aetheris quality <preset>`

Works on any vanilla 1.21.11 server with Fabric API + Fabric Loader installed client-side.
`broadcastStorms` in `config/aetheris-common.json` is off by default; enabling it sends only
visual storm-cell enhancement packets from the server.

## Rules

Every change must survive the [Fair Play Charter](AI_IMPLEMENTER_RULES.md). No cheats, no movement
authority, no synthesized gameplay packets, no occlusion bypass, no telemetry.
