package com.shioh.sengoku.network;

import com.shioh.sengoku.SengokuNeoForge;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record PatrolMusicPayload(boolean active) implements CustomPacketPayload {
    public static final Type<PatrolMusicPayload> TYPE = new Type(SengokuNeoForge.asId("patrol_music"));
    public static final StreamCodec<FriendlyByteBuf, PatrolMusicPayload> CODEC = StreamCodec.of(
        (buf, payload) -> buf.writeBoolean(payload.active()), buf -> new PatrolMusicPayload(buf.readBoolean())
    );

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
