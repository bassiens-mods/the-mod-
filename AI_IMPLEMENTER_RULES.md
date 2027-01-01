# Implementer Rules (Fair Play Charter)

*Shipped verbatim in the repository root per F-2701. If any specification in `read.me` conflicts
with this file, this file wins.*

> You are building a Fabric 1.21.11, Java 21 visual mod. You may implement: rendering, lighting,
> particles, fluid/cloth *visual* simulation, camera observation, cosmetic personas, and client-only
> presentation. You must never implement cheats, exploit tools, ban-evasion, server packet forgery,
> or gameplay automation. The only movement-view exception is guardrailed Freecam (F-2131 family).
> The only "alt" exception is Alt Personas/Alt Outfits (visual). No other exceptions exist.

## Enforced engineering rules

- **F-2702** — Forbidden capabilities are enumerated in `FORBIDDEN_CAPABILITIES.json` and checked in CI.
- **F-2703** — No synthesized gameplay packets. Only weather/cosmetic enhancement payloads on bridged servers.
- **F-2704** — No entity attribute, ability, or collision writes.
- **F-2705** — No occlusion bypass; every visual effect respects depth and line of sight.
- **F-2706** — No hidden-data structures (off-screen entity lists, unloaded chunks, unopened containers).
- **F-2707** — No movement authority; client code never writes player position or velocity on a server.
- **F-2708** — Input observes and forwards; never constructs, reorders, suppresses, or replays attack/use events.
- **F-2709** — Banned-API static gate runs in CI (`scripts/charter_gate.py`).
- **F-2710** — Mixin allowlist: only `GameRendererMixin` (frame-clock probe) ships at this phase.
- **F-2717** — No telemetry, no phone-home, no license servers, no remote kill-switches.
- **F-2718** — AI-written code passes the same gates as human code.

## Accessibility and safety (non-negotiable)

- Photosensitivity safe mode caps flashes at <= 3/s and removes strobe/beacon shaders.
- Motion-comfort mode zeroes camera banking and reduce-distortion paths.
- Colorblind High-Vis profiles are data-driven and reversible.
- Vanilla readability (break cracks, enchant glint, hearts/hunger) is never modified.
