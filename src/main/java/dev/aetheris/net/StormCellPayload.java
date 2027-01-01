package dev.aetheris.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Authoritative storm cell message (F-657 / F-1327). Typed immutable record with an explicit
 * codec; enhancement payload only — never carries gameplay state or synthesized input.
 */
public record StormCellPayload(int id, double x, double z, float radius, float intensity, long seed)
        implements CustomPacketPayload {

    public static final Type<StormCellPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("aetheris", "storm_cell"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StormCellPayload> CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeVarInt(p.id());
                        buf.writeDouble(p.x());
                        buf.writeDouble(p.z());
                        buf.writeFloat(p.radius());
                        buf.writeFloat(p.intensity());
                        buf.writeLong(p.seed());
                    },
                    buf -> new StormCellPayload(
                            buf.readVarInt(), buf.readDouble(), buf.readDouble(),
                            buf.readFloat(), buf.readFloat(), buf.readLong())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
