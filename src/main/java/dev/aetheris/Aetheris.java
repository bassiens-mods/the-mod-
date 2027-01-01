package dev.aetheris;

import dev.aetheris.command.AetherisCommand;
import dev.aetheris.config.CommonConfig;
import dev.aetheris.net.StormCellPayload;
import dev.aetheris.weather.StormField;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entrypoint: typed payloads, read-only commands, optional authoritative storm sync. */
public final class Aetheris implements ModInitializer {
    public static final String MOD_ID = "aetheris";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommonConfig.load();
        PayloadTypeRegistry.playS2C().register(StormCellPayload.TYPE, StormCellPayload.CODEC);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                AetherisCommand.register(dispatcher));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            CommonConfig.Data cfg = CommonConfig.get();
            if (!cfg.broadcastStorms) return;
            long tick = server.getTickCount();
            if (tick % cfg.broadcastIntervalTicks != 0) return;
            var overworld = server.getLevel(net.minecraft.world.level.Level.OVERWORLD);
            if (overworld == null) return;
            StormField field = new StormField(overworld.getSeed());
            for (var player : server.getPlayerList().getPlayers()) {
                var level = player.level();
                var cells = field.cellsNear(player.getX(), player.getZ(), level.getGameTime());
                for (var cell : cells) {
                    ServerPlayNetworking.send(player, new StormCellPayload(
                            (int) cell.id(), cell.x(), cell.z(), cell.radius(), cell.intensity(), field.seed()));
                }
            }
        });

        LOG.info("Project Aetheris common initialized ({} / MC {})", MOD_ID, "1.21.11");
    }
}
