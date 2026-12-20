package com.drakaris.network;

import com.drakaris.Drakaris;
import com.drakaris.entity.DragonEntity;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Enviado do cliente ao servidor quando o jogador aperta a tecla de cuspir fogo. */
public record BreatheFirePayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BreatheFirePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Drakaris.MODID, "breathe_fire"));

    public static final StreamCodec<ByteBuf, BreatheFirePayload> CODEC =
            StreamCodec.unit(new BreatheFirePayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BreatheFirePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player.getVehicle() instanceof DragonEntity dragon && dragon.getControllingPassenger() == player) {
                dragon.breatheFire();
            }
        });
    }
}
