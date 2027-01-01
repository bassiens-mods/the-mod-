#!/usr/bin/env python3
"""Fair Play Charter static gate (F-2709 / F-2710). Pure stdlib, runs in CI."""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REGISTRY = ROOT / "FORBIDDEN_CAPABILITIES.json"


def main() -> int:
    cfg = json.loads(REGISTRY.read_text(encoding="utf-8"))
    java_files = sorted((ROOT / "src").rglob("*.java"))
    violations: list[str] = []

    for path in java_files:
        text = path.read_text(encoding="utf-8")
        for rule in cfg["bannedJavaPatterns"]:
            pattern = re.compile(rule["regex"])
            for line_no, line in enumerate(text.splitlines(), 1):
                stripped = line.strip()
                if stripped.startswith("//") or stripped.startswith("*"):
                    continue
                if pattern.search(line):
                    rel = path.relative_to(ROOT)
                    violations.append(
                        f"{rel}:{line_no}: banned API '{rule['id']}' ({rule['note']})"
                    )
        for line_no, line in enumerate(text.splitlines(), 1):
            if "TODO" in line or "FIXME" in line:
                violations.append(f"{path.relative_to(ROOT)}:{line_no}: placeholder marker")

    for mixin_cfg in sorted((ROOT / "src").rglob("*.mixins.json")):
        data = json.loads(mixin_cfg.read_text(encoding="utf-8"))
        pkg = data.get("package", "")
        for entry in data.get("client", []) + data.get("common", []) + data.get("server", []):
            name = entry.split(".")[-1]
            if name not in cfg["allowedMixins"]:
                violations.append(
                    f"{mixin_cfg.relative_to(ROOT)}: mixin '{pkg}.{entry}' is not on the allowlist"
                )

    if violations:
        print("Charter gate FAILED:")
        for v in violations:
            print("  -", v)
        return 1
    print(f"Charter gate PASSED ({len(java_files)} Java files, "
          f"{len(cfg['bannedJavaPatterns'])} banned API patterns, "
          f"{len(cfg['allowedMixins'])} allowed mixins).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
