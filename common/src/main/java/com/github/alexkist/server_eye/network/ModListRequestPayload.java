package com.github.alexkist.server_eye.network;

import com.github.alexkist.server_eye.Constants;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ModListRequestPayload() implements CustomPacketPayload {

    public static final ModListRequestPayload INSTANCE = new ModListRequestPayload();

    public static final Type<ModListRequestPayload> TYPE = new Type<>(Constants.id("mod_list_request"));

    public static final StreamCodec<ByteBuf, ModListRequestPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}