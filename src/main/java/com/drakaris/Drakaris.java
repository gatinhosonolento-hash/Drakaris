package com.drakaris;

import com.drakaris.entity.DragonEntity;
import com.drakaris.network.BreatheFirePayload;
import com.drakaris.registry.ModEntities;
import com.drakaris.registry.ModItems;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(Drakaris.MODID)
public class Drakaris {
    public static final String MODID = "drakaris";

    public Drakaris(IEventBus modEventBus, ModContainer modContainer) {
        ModEntities.ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModItems.TABS.register(modEventBus);

        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::registerPayloads);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.DRAGON.get(), DragonEntity.createAttributes().build());
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                BreatheFirePayload.TYPE,
                BreatheFirePayload.CODEC,
                BreatheFirePayload::handle);
    }
}
