package dev.aetheris.client.compat;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Feature-detection adapter (Section 32.2 / F-1346). Optional mods are suggested, never required;
 * unknown combinations degrade gracefully instead of hard-crashing.
 */
public final class CompatibilityProbe {
    private CompatibilityProbe() {}

    public static boolean loaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    /** Sky ownership arbitration (Section 23): an active Iris pack always wins over native sky. */
    public static boolean irisOwnsSky(boolean irisPackActive) {
        return loaded("iris") && irisPackActive;
    }

    /** Sodium rebuilds render order, so chunk-material mixins stay disabled when Sodium is present. */
    public static boolean sodiumPresent() {
        return loaded("sodium");
    }

    public static String summary() {
        return "sodium=" + sodiumPresent() + " iris=" + loaded("iris")
                + " modmenu=" + loaded("modmenu");
    }
}
