package dev.aetheris.client;

import dev.aetheris.net.StormCellPayload;
import dev.aetheris.weather.StormField;
import dev.aetheris.weather.WeatherSampler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Two-source weather cache (F-1335..F-1337). Authoritative bridge cells win; otherwise a
 * throttled local deterministic estimate is used for visuals only, never gameplay.
 */
public final class WeatherCellCache {
    private static final long STALE_TICKS = 200L;

    private final Map<Integer, StormCellPayload> authoritative = new HashMap<>();
    private StormField localField = new StormField(0L);
    private List<StormField.Cell> localCells = List.of();
    private final List<StormField.Cell> effective = new ArrayList<>();
    private long lastAuthoritativeTick = Long.MIN_VALUE;

    public void upsertAuthoritative(StormCellPayload p) {
        authoritative.put(p.id(), p);
    }

    public void tick(double px, double pz, long gameTime) {
        if (!authoritative.isEmpty()) {
            lastAuthoritativeTick = gameTime;
            effective.clear();
            for (StormCellPayload p : authoritative.values()) {
                effective.add(new StormField.Cell(Integer.toUnsignedLong(p.id()),
                        p.x(), p.z(), p.radius(), p.intensity()));
            }
            return;
        }
        if (gameTime % 20L == 0L) {
            localCells = localField.cellsNear(px, pz, gameTime);
        }
        effective.clear();
        effective.addAll(localCells);
    }

    public void setLocalSeed(long seed) { localField = new StormField(seed); }

    /** Clears all state on disconnect so storms never follow the player to another server. */
    public void clear() {
        authoritative.clear();
        localCells = List.of();
        effective.clear();
        lastAuthoritativeTick = Long.MIN_VALUE;
    }

    public boolean isBridged(long gameTime) {
        return !authoritative.isEmpty() && gameTime - lastAuthoritativeTick <= STALE_TICKS;
    }

    public List<StormField.Cell> cells() { return effective; }

    public float intensityAt(double px, double pz) {
        return WeatherSampler.intensityAt(effective, px, pz);
    }
}
