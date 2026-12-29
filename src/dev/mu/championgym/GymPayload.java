package dev.mu.championgym;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Servidor -> cliente abre/atualiza a tela; cliente -> servidor manda action: 0..8 escolhe a insignia, TOGGLE abre/fecha. */
record GymPayload(BlockPos pos, int badge, boolean open, int wins, int losses, int action) implements CustomPacketPayload {
    static final int TOGGLE = Gym.CAPS.length;
    static final Type<GymPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("championgym", "board"));
    static final StreamCodec<RegistryFriendlyByteBuf, GymPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, GymPayload::pos,
            ByteBufCodecs.VAR_INT, GymPayload::badge,
            ByteBufCodecs.BOOL, GymPayload::open,
            ByteBufCodecs.VAR_INT, GymPayload::wins,
            ByteBufCodecs.VAR_INT, GymPayload::losses,
            ByteBufCodecs.VAR_INT, GymPayload::action,
            GymPayload::new);

    @Override
    public Type<GymPayload> type() {
        return TYPE;
    }
}
