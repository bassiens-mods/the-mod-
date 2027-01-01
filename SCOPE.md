# Aetheris capability scope

The master prompt (`bassiens-mods/promt-`, `read.me`) specifies 3,800 numbered features.
This document records exactly what the current build implements, what is partial, and what is
planned — no stub is presented as finished.

## Implemented (Phase 1 + vertical slice)

| Capability | Where | Notes |
|---|---|---|
| Deterministic moving storm fronts | `weather/StormField`, `WeatherSampler`, `WindField` | Pure functions of seed + position + tick; identical on client/server. 1024-block regions, 3×3 neighbourhood, smooth form/dissipate envelope. |
| Optional authoritative storm sync | `net/StormCellPayload`, `Aetheris`, `client/WeatherCellCache` | Typed `CustomPacketPayload`; server broadcast off by default (`broadcastStorms=false`); client falls back to local deterministic estimate; state clears on disconnect. |
| AEROS-style particle simulation (CPU path) | `particle/AerosPool`, `EmissionProfile` | Structure-of-arrays pool, hard capacity (oldest overwritten — never allocates on overflow), curl-noise advection, rain→steam ground conversion, biome/time/weather profiles. |
| Adaptive quality | `core/Preset`, `QualityManager`, `ConfigSanitizer` | POTATO..CINEMATIC ladder, GPU-renderer string heuristics, frame-time EMA degrade (>26 ms) / upgrade (<13 ms) with cooldown. |
| Frame budget + benchmark | `core/FrameBudget`, `client/FrameClock`, `mixin/GameRendererMixin`, `bench/*` | Ring-buffer p50/p95/p99/peak/EMA; single allowlisted mixin observing `GameRenderer.render` HEAD/TAIL only; `/aetheris bench <scene> [frames]` reports to log + chat. |
| Accessibility precedence | `core/ConfigSanitizer`, client/common configs | Photosensitivity flash cap ≤3/s always wins; motion comfort zeroes camera banking (18° clamp otherwise); particle budget capped by preset. |
| Shader Forge (data layer) | `shader/*`, `data/aetheris/shaders/*` | 20 validated definitions with per-shader ms costs and safe-mode behaviour; 20 signature recipes referencing only known shaders; 6 GLSL 330 sources checked in CI; tweak-pack validator allowlists uniforms and bans depth/texture/`#version` tricks. |
| Math/physics kernels | `math/CurlNoise`, `SpringDamper`, `VerletCloth`, `TwoBoneIk`, `AnchorMath`, `ContrastChecker` | Deterministic, dependency-free, unit-tested (curl divergence ≈ 0, IK reach clamp, cloth pinning). |
| Client UX | `client/config/ConfigScreen`, `HudOverlay`, `AetherisKeybinds` | F8 settings, F6 telemetry overlay (off by default), `/aetheris config|overlay|quality`. |
| Compatibility probe | `client/compat/CompatibilityProbe`, `AI_IMPLEMENTER_RULES.md` | Feature detection instead of version sniffing; Iris sky-ownership arbitration; Sodium-safe policy. |
| Commands (read-only) | `command/AetherisCommand`, client commands | `/aetheris`, `/aetheris storm`; nothing mutates world/player state. |
| Fair Play Charter enforcement | `FORBIDDEN_CAPABILITIES.json`, `scripts/charter_gate.py`, CI | Banned-API regex gate + mixin allowlist + placeholder scan run on every push/PR. |

## Partial / next phases

| Capability | Status |
|---|---|
| Instanced GPU particle renderer (compute + instanced quads, 16k target) | Data/spec ready (`AerosPool` mirrors GPU layout); renderer not yet wired into the Fabric render graph. CPU fallback is the shipping path. |
| Fullscreen shader passes (aurora, rim, liquid glass, …) | GLSL sources + registry exist and are syntax-checked; not yet attached as render passes. |
| Volumetrics, weather shadows, light clusters | Preset budgets declared (`cloudSteps`, `lightClusters`); rendering not implemented. |
| Persona engine (Second Skin, METAMORPH, accessories) | Math kernels done (spring, cloth, IK, anchors); model/cosmetic layer not implemented. |
| Audio DSP (weather-reactive ambience) | Not implemented. |
| Alias reconciliation with prompt §20 (`LumenMod.java`, `/lumen bench`) | Current build uses `Aetheris` naming from §87–88 scaffold (`/aetheris bench`). §20 aliases tracked as a known naming divergence. |

## Non-negotiable invariants (all phases)

- No cheats: no movement authority, no synthesized gameplay packets, no occlusion bypass, no telemetry.
- Zero allocation in per-tick hot paths (bounded pools, hard caps).
- Photosensitivity flash cap and vanilla readability always take precedence over visual features.
- Compatibility through feature detection (`CompatibilityProbe`), never by assuming another mod's internals.
- Deterministic world simulation: same seed + inputs ⇒ same weather everywhere.

## Verification

```bash
./gradlew build validateMixinNames   # compile + JUnit + mixin validation (CI runs this)
python3 scripts/validate_data.py     # metadata / shader / recipe / lang schema
python3 scripts/charter_gate.py      # Fair Play Charter static gate
```

GitHub Actions (`.github/workflows/build.yml`) runs all of the above plus a `glslangValidator`
pass over every GLSL source on each push and pull request.
