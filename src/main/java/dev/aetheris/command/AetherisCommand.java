package dev.aetheris.command;

import com.mojang.brigadier.CommandDispatcher;
import dev.aetheris.Aetheris;
import dev.aetheris.config.CommonConfig;
import dev.aetheris.weather.StormField;
import dev.aetheris.weather.WeatherSampler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/** Read-only server commands. Never mutates world, entities or player state. */
public final class AetherisCommand {
    private AetherisCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("aetheris")
                .executes(ctx -> {
                    var src = ctx.getSource();
                    var cfg = CommonConfig.get();
                    src.sendSuccess(() -> Component.literal(
                            "Project Aetheris 0.1.0 | storm broadcast: "
                                    + (cfg.broadcastStorms ? "on" : "off")
                                    + " | client-only visuals always active"), false);
                    return 1;
                })
                .then(Commands.literal("storm")
                        .executes(ctx -> {
                            var src = ctx.getSource();
                            var player = src.getPlayer();
                            if (player == null) {
                                src.sendFailure(Component.literal("Run /aetheris storm as a player."));
                                return 0;
                            }
                            StormField field = new StormField(player.level().getSeed());
                            var cells = field.cellsNear(player.getX(), player.getZ(), player.level().getGameTime());
                            float intensity = WeatherSampler.intensityAt(cells, player.getX(), player.getZ());
                            src.sendSuccess(() -> Component.literal(String.format(java.util.Locale.ROOT,
                                    "Storm cells nearby: %d | local intensity: %.2f | regime: %s",
                                    cells.size(), intensity, WeatherSampler.regime(intensity))), false);
                            return 1;
                        })));
        Aetheris.LOG.debug("Registered /aetheris commands");
    }
}
