package dev.aetheris.shader;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Sandboxed GLSL module gate (F-3764). Rejects depth-state changes, entity uniforms outside the
 * allowlist, external texture fetches and preprocessor escape hatches with line-numbered errors.
 */
public final class TweakPackValidator {
    private static final Set<String> ALLOWED_UNIFORMS = Set.of(
            "uTime", "uResolution", "uCameraPos", "uSunDir", "uStormIntensity", "uTint", "uIntensity"
    );

    private TweakPackValidator() {}

    public static List<String> validate(String glsl) {
        List<String> errors = new ArrayList<>();
        if (glsl == null || glsl.isBlank()) {
            errors.add("1: empty module");
            return errors;
        }
        String[] lines = glsl.split("\\R", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].strip();
            if (line.isEmpty() || line.startsWith("//")) continue;
            String lower = line.toLowerCase(Locale.ROOT);
            int lineNo = i + 1;

            if (lower.contains("gl_fragdepth") || lower.contains("gldepthfunc") || lower.contains("gldepthmask")) {
                errors.add(lineNo + ": depth-state changes are prohibited");
            }
            if (lower.contains("texelfetch") || lower.contains("texture(") || lower.contains("sampler")) {
                errors.add(lineNo + ": external texture fetches are prohibited");
            }
            if (line.startsWith("#version") || line.startsWith("#extension")) {
                errors.add(lineNo + ": preprocessor directives are prohibited in tweak modules");
            }
            if (lower.startsWith("uniform ")) {
                String[] tokens = line.split("\\s+");
                if (tokens.length >= 3) {
                    String name = tokens[2].replace(";", "").replaceAll("\\[.*$", "");
                    if (!ALLOWED_UNIFORMS.contains(name)) {
                        errors.add(lineNo + ": uniform '" + name + "' is not on the allowlist");
                    }
                } else {
                    errors.add(lineNo + ": malformed uniform declaration");
                }
            }
        }
        return errors;
    }
}
