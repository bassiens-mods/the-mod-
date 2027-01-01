package dev.aetheris.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.aetheris.Aetheris;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Read-only input observation: only toggles Aetheris UI (F-2708 input passthrough). */
public final class AetherisKeybinds {
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Aetheris.MOD_ID, "main"));

    public static final KeyMapping TOGGLE_OVERLAY = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.aetheris.overlay", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F6, CATEGORY));

    public static final KeyMapping OPEN_SETTINGS = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.aetheris.settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F8, CATEGORY));

    private AetherisKeybinds() {}

    /** Touching this method triggers static registration of all keybindings. */
    public static void init() {
        // Intentionally empty: class initialization registers the mappings above.
    }
}
