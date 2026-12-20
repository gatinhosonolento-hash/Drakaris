package com.drakaris.registry;

import com.drakaris.Drakaris;
import com.drakaris.entity.DragonEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Drakaris.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<DragonEntity>> DRAGON =
            ENTITIES.register("dragon", () -> EntityType.Builder
                    .of(DragonEntity::new, MobCategory.CREATURE)
                    .sized(1.8F, 1.9F)
                    .eyeHeight(1.6F)
                    .passengerAttachments(1.5F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("dragon"));
}
