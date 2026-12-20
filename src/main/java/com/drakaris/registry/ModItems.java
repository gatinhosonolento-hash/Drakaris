package com.drakaris.registry;

import com.drakaris.Drakaris;
import com.drakaris.item.DragonEggItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEgg;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Drakaris.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Drakaris.MODID);

    public static final DeferredItem<Item> DRAGON_EGG_BLACK = ITEMS.register("dragon_egg_black",
            () -> new DragonEggItem(0, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> DRAGON_EGG_GREEN = ITEMS.register("dragon_egg_green",
            () -> new DragonEggItem(1, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> DRAGON_EGG_CREAM = ITEMS.register("dragon_egg_cream",
            () -> new DragonEggItem(2, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final DeferredItem<Item> DRAGON_SCALE = ITEMS.registerSimpleItem("dragon_scale");

    public static final DeferredItem<DeferredSpawnEgg> DRAGON_SPAWN_EGG = ITEMS.register("dragon_spawn_egg",
            () -> new DeferredSpawnEgg(ModEntities.DRAGON, 0x1B1B1F, 0xA3201B, new Item.Properties()));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.drakaris"))
                    .icon(() -> new ItemStack(DRAGON_EGG_BLACK.get()))
                    .displayItems((params, output) -> {
                        output.accept(DRAGON_EGG_BLACK.get());
                        output.accept(DRAGON_EGG_GREEN.get());
                        output.accept(DRAGON_EGG_CREAM.get());
                        output.accept(DRAGON_SCALE.get());
                        output.accept(DRAGON_SPAWN_EGG.get());
                    })
                    .build());
}
