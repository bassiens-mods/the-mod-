package dev.aetheris.shader;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShaderRegistryTest {
    private ShaderRegistry loadBuiltins() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/data/aetheris/shaders/shaders.json")) {
            assertNotNull(in, "shaders.json must be on the test classpath");
            ShaderRegistry registry = new ShaderRegistry();
            registry.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return registry;
        }
    }

    @Test
    void twentyDefinitionsAndBudgetInsideContract() throws Exception {
        ShaderRegistry registry = loadBuiltins();
        assertEquals(20, registry.size());
        assertNotNull(registry.get("liquid_glass"));
        assertTrue(registry.combinedCostMs(false) < 6.7f, "balanced budget exceeded");
        assertTrue(registry.combinedCostMs(true) < registry.combinedCostMs(false));
        assertFalse(registry.get("lightning_ion").enabledInSafeMode(true));
    }

    @Test
    void recipesReferenceKnownShaders() throws Exception {
        ShaderRegistry registry = loadBuiltins();
        try (InputStream in = getClass().getResourceAsStream("/data/aetheris/recipes/signature_looks.json")) {
            assertNotNull(in);
            JsonArray recipes = JsonParser.parseReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            assertEquals(20, recipes.size());
            for (var e : recipes) {
                JsonObject o = e.getAsJsonObject();
                o.getAsJsonObject("shaders").keySet().forEach(id ->
                        assertNotNull(registry.get(id), "recipe references unknown shader: " + id));
            }
        }
    }

    @Test
    void tweakPackGateRejectsUnsafeModules() {
        assertTrue(TweakPackValidator.validate("vec3 c = uTint * uIntensity;").isEmpty());
        List<String> errors = TweakPackValidator.validate(
                "#version 330 core\n" +
                "uniform vec3 uSecretEntity;\n" +
                "void main() { gl_FragDepth = 0.5; vec4 t = texture(uTex, vUv); }\n");
        assertTrue(errors.size() >= 4, "expected multiple violations: " + errors);
        assertTrue(errors.stream().anyMatch(s -> s.startsWith("1:")));
        assertTrue(errors.stream().anyMatch(s -> s.contains("depth-state")));
        assertTrue(errors.stream().anyMatch(s -> s.contains("texture fetches")));
        assertTrue(errors.stream().anyMatch(s -> s.contains("allowlist")));
    }
}
