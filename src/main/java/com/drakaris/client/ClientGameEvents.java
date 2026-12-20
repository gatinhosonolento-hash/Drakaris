package com.drakaris.client;

import com.drakaris.Drakaris;
import com.drakaris.entity.DragonEntity;
import com.drakaris.network.BreatheFirePayload;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Drakaris.MODID, value = Dist.CLIENT)
public class ClientGameEvents {
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        while (ClientModEvents.BREATHE_KEY.consumeClick()) {
            if (mc.player.getVehicle() instanceof DragonEntity) {
                PacketDistributor.sendToServer(new BreatheFirePayload());
            }
        }
    }
}
