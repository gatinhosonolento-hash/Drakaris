package com.drakaris.item;

import com.drakaris.entity.DragonEntity;
import com.drakaris.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Ovo de dragão: clique em um bloco para chocar um filhote que já nasce domado. */
public class DragonEggItem extends Item {
    private final int variant;

    public DragonEggItem(int variant, Properties properties) {
        super(properties);
        this.variant = variant;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        DragonEntity dragon = ModEntities.DRAGON.get().create(server);
        if (dragon == null) {
            return InteractionResult.FAIL;
        }

        dragon.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, context.getRotation(), 0.0F);
        dragon.setVariant(this.variant);
        dragon.setGrowth(0);

        Player player = context.getPlayer();
        if (player != null) {
            dragon.tame(player);
        }

        server.addFreshEntity(dragon);
        server.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.NEUTRAL, 1.0F, 0.6F);
        context.getItemInHand().consume(1, player);
        return InteractionResult.CONSUME;
    }
}
