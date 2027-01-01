#!/usr/bin/env python3
"""Validates mod metadata, shader definitions, recipe references and lang JSON."""
from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "src/main/resources/data/aetheris"


def fail(msg: str) -> None:
    print("DATA VALIDATION FAILED:", msg)
    sys.exit(1)


def main() -> None:
    mod = json.loads((ROOT / "src/main/resources/fabric.mod.json").read_text(encoding="utf-8"))
    for key in ("schemaVersion", "id", "version", "name", "entrypoints", "depends"):
        if key not in mod:
            fail(f"fabric.mod.json missing '{key}'")

    shaders = json.loads((DATA / "shaders/shaders.json").read_text(encoding="utf-8"))
    if len(shaders) != 20:
        fail(f"expected 20 shader definitions, got {len(shaders)}")
    ids: set[str] = set()
    for s in shaders:
        for key in ("id", "title", "family", "costMs", "safeMode", "uniforms"):
            if key not in s:
                fail(f"shader missing '{key}': {s}")
        if s["id"] in ids:
            fail(f"duplicate shader id: {s['id']}")
        ids.add(s["id"])
        if s["safeMode"] not in ("off", "static", "reduced"):
            fail(f"invalid safeMode for {s['id']}")
        glsl = s.get("glslFile")
        if glsl and not (DATA / "shaders/glsl" / glsl).is_file():
            fail(f"missing GLSL source for {s['id']}: {glsl}")

    recipes = json.loads((DATA / "recipes/signature_looks.json").read_text(encoding="utf-8"))
    if len(recipes) != 20:
        fail(f"expected 20 signature recipes, got {len(recipes)}")
    for r in recipes:
        for shader_id in r.get("shaders", {}):
            if shader_id not in ids:
                fail(f"recipe '{r.get('id')}' references unknown shader '{shader_id}'")

    lang = json.loads((ROOT / "src/main/resources/assets/aetheris/lang/en_us.json").read_text(encoding="utf-8"))
    for key in ("key.category.aetheris.main", "key.aetheris.overlay", "key.aetheris.settings"):
        if key not in lang:
            fail(f"missing lang key: {key}")

    print(f"Data validation PASSED ({len(shaders)} shaders, {len(recipes)} recipes, {len(lang)} lang keys).")


if __name__ == "__main__":
    main()
