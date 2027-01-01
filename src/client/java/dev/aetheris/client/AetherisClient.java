package dev.aetheris.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.aetheris.Aetheris;
import dev.aetheris.bench.BenchReport;
import dev.aetheris.bench.BenchScenes;
import dev.aetheris.client.compat.CompatibilityProbe;
import dev.aetheris.client.config.ClientConfig;
import dev.aetheris.client.config.ConfigScreen;
import dev.aetheris.client.input.AetherisKeybinds;
import dev.aetheris.client.render.HudOverlay;
import dev.aetheris.core.FrameBudget;
import dev.aetheris.core.Preset;
import dev.aetheris.core.QualityManager;
import dev.aetheris.net.StormCellPayload;
import dev.aetheris.particle.AerosPool;
import dev.aetheris.particle.EmissionProfile;
import dev.aetheris.shader.ShaderRegistry;
import dev.aetheris.weather.WindField;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;

/** Client entrypoint: deterministic atmosphere, adaptive quality and telemetry. */
public final class AetherisClient implements ClientModInitializer {
    public static final WeatherCellCache CELLS = new WeatherCellCache();
    private static final AerosPool PARTICLES = new AerosPool(64_000, 0xAE7E15L);
    private static final QualityManager QUALITY =
            new QualityManager(FrameClock.BUDGET, Preset.BALANCED, true);

    private static BenchState pendingBench;
    private static ShaderRegistry shaders = new ShaderRegistry();
    private static WindField windField;
    private static long windSeed = Long.MIN_VALUE;

    public static WeatherCellCache cells() { return CELLS; }
    public static AerosPool particles() { return PARTICLES; }
    public static QualityManager quality() { return QUALITY; }
    public static ShaderRegistry shaders() { return shaders; }

    @Override
    public void onInitializeClient() {
        ClientConfig.load();
        loadShaders();
        AetherisKeybinds.init(); // trigger keybinding registration
        HudOverlay.register();

        ClientPlayNetworking.registerGlobalReceiver(StormCellPayload.TYPE,
                (payload, context) -> CELLS.upsertAuthoritative(payload));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.level != null) CELLS.setLocalSeed(localWorldSeed(client.level));
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            CELLS.clear();
            PARTICLES.clear();
            FrameClock.BUDGET.reset();
            pendingBench = null;
        });

        ClientTickEvents.END_CLIENT_TICK.register(AetherisClient::tick);
        ClientCommandRegistrationCallback.EVENT.register(AetherisClient::registerCommands);
        Aetheris.LOG.info("Project Aetheris client initialized | {}", CompatibilityProbe.summary());
    }

    private static void loadShaders() {
        try (var stream = AetherisClient.class.getResourceAsStream("/data/aetheris/shaders/shaders.json")) {
            if (stream == null) {
                Aetheris.LOG.warn("Shader manifest missing; Shader Forge disabled");
                return;
            }
            ShaderRegistry registry = new ShaderRegistry();
            registry.load(new java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8));
            shaders = registry;
            Aetheris.LOG.info("Shader Forge loaded {} definitions (balanced budget {:.2f} ms)",
                    registry.size(), registry.combinedCostMs(ClientConfig.get().photosensitivitySafeMode));
        } catch (Exception e) {
            Aetheris.LOG.warn("Shader manifest invalid; Shader Forge disabled safely", e);
            shaders = new ShaderRegistry();
        }
    }

    private static void tick(net.minecraft.client.Minecraft client) {
        while (AetherisKeybinds.TOGGLE_OVERLAY.consumeClick()) {
            ClientConfig.get().showHudOverlay = !ClientConfig.get().showHudOverlay;
            ClientConfig.save();
        }
        while (AetherisKeybinds.OPEN_SETTINGS.consumeClick()) {
            client.setScreen(new ConfigScreen(client.screen));
        }

        if (client.level == null || client.player == null) return;
        long gameTime = client.level.getGameTime();
        CELLS.tick(client.player.getX(), client.player.getZ(), gameTime);

        if (QUALITY.update(System.nanoTime())) {
            ClientConfig.get().preset = QUALITY.preset().name();
            ClientConfig.get().particleBudget = Math.min(ClientConfig.get().particleBudget,
                    QUALITY.preset().particleCap());
            Aetheris.LOG.info("Adaptive quality -> {}", QUALITY.preset());
        }

        ClientConfig.Data cfg = ClientConfig.get();
        if (cfg.stormVisuals) {
            float intensity = CELLS.intensityAt(client.player.getX(), client.player.getZ());
            long dayPhase = Math.floorMod(client.level.getDayTime(), 24_000L);
            boolean night = dayPhase > 12_000L && dayPhase < 23_000L;
            EmissionProfile profile = EmissionProfile.select("plains", intensity, night);
            long worldSeed = localWorldSeed(client.level);
            if (windField == null || windSeed != worldSeed) {
                windField = new WindField(worldSeed);
                windSeed = worldSeed;
            }
            float[] w = windField.sample(client.player.getX(), client.player.getZ(), gameTime, CELLS.cells());
            int budget = cfg.particleBudget;
            int spawnCount = (int) (profile.rate() * Math.min(budget, 160) * 0.25f);
            for (int i = 0; i < spawnCount; i++) {
                double angle = (gameTime * 0.13 + i * 2.39996) % (Math.PI * 2.0);
                float radius = 6f + (i % 17) * 1.3f;
                PARTICLES.spawn(
                        (float) (client.player.getX() + Math.cos(angle) * radius),
                        (float) client.player.getY() + 0.5f + (i % 5) * 0.4f,
                        (float) (client.player.getZ() + Math.sin(angle) * radius),
                        2.5f + (i % 7) * 0.35f,
                        0.08f + (i % 3) * 0.03f,
                        profile == EmissionProfile.CHERRY_PETALS ? AerosPool.KIND_PETAL : AerosPool.KIND_MOTE);
            }
            PARTICLES.tick(0.05f, w[0], w[1], profile.turbulence(),
                    (float) client.player.getY() - 0.2f);
        }

        if (pendingBench != null) {
            FrameBudget b = FrameClock.BUDGET;
            if (b.sampleCount() - pendingBench.startSamples() >= pendingBench.frames()) {
                BenchReport report = new BenchReport(pendingBench.scene().id(), pendingBench.frames(),
                        b.p50Millis(), b.p95Millis(), b.p99Millis(), b.peakMillis(), b.emaMillis(),
                        PARTICLES.alive(), QUALITY.preset().name());
                Aetheris.LOG.info(report.format());
                client.player.displayClientMessage(Component.literal(report.format()), false);
                pendingBench = null;
            }
        }
    }

    /**
     * Stable visual-only seed for the local deterministic fallback. The client does not expose
     * the server world seed in 1.21.11 (ServerLevel-only), so derive from the dimension id;
     * authoritative server cells override this whenever the bridge is active.
     */
    private static long localWorldSeed(net.minecraft.client.multiplayer.ClientLevel level) {
        return 31L * level.dimension().identifier().toString().hashCode() + 0xAE7E155L;
    }

    private record BenchState(BenchScenes scene, int frames, int startSamples) {}

    private static void registerCommands(
            CommandDispatcher<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource> dispatcher,
            CommandBuildContext context) {
        dispatcher.register(ClientCommandManager.literal("aetheris")
                .then(ClientCommandManager.literal("bench")
                        .then(ClientCommandManager.argument("scene",
                                StringArgumentType.word())
                                .executes(cmd -> startBench(cmd.getSource(),
                                        BenchScenes.fromId(
                                                StringArgumentType.getString(cmd, "scene")),
                                        120))
                                .then(ClientCommandManager.argument("frames",
                                                com.mojang.brigadier.arguments.IntegerArgumentType.integer(20, 600))
                                        .executes(cmd -> startBench(cmd.getSource(),
                                                BenchScenes.fromId(
                                                        StringArgumentType.getString(cmd, "scene")),
                                                com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(cmd, "frames"))))))
                .then(ClientCommandManager.literal("config").executes(cmd -> {
                    cmd.getSource().getClient().setScreen(new ConfigScreen(
                            cmd.getSource().getClient().screen));
                    return 1;
                }))
                .then(ClientCommandManager.literal("overlay").executes(cmd -> {
                    ClientConfig.get().showHudOverlay = !ClientConfig.get().showHudOverlay;
                    ClientConfig.save();
                    return 1;
                }))
                .then(ClientCommandManager.literal("quality")
                        .then(ClientCommandManager.argument("preset",
                                StringArgumentType.word())
                                .executes(cmd -> {
                                    String name = StringArgumentType.getString(cmd, "preset");
                                    Preset parsed = Preset.fromName(name, null);
                                    if (parsed == null) {
                                        cmd.getSource().sendError(Component.literal("Unknown preset: " + name));
                                        return 0;
                                    }
                                    QUALITY.setPreset(parsed);
                                    ClientConfig.get().preset = parsed.name();
                                    ClientConfig.save();
                                    cmd.getSource().sendFeedback(Component.literal("Aetheris quality: " + parsed.name()));
                                    return 1;
                                }))));
    }

    private static int startBench(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source,
                                  BenchScenes scene, int frames) {
        if (source.getClient().level == null) {
            source.sendError(Component.literal("Join a world before running a benchmark."));
            return 0;
        }
        pendingBench = new BenchState(scene, frames, FrameClock.BUDGET.sampleCount());
        source.sendFeedback(Component.literal(
                "Benchmarking " + scene.id() + " for " + frames + " frames..."));
        return 1;
    }
}
