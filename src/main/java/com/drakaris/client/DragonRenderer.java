package com.drakaris.client;

import com.drakaris.Drakaris;
import com.drakaris.entity.DragonEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DragonRenderer extends MobRenderer<DragonEntity, DragonModel> {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[DragonEntity.VARIANTS];

    static {
        for (int i = 0; i < TEXTURES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(Drakaris.MODID, "textures/entity/dragon_" + i + ".png");
        }
    }

    public DragonRenderer(EntityRendererProvider.Context context) {
        super(context, new DragonModel(context.bakeLayer(DragonModel.LAYER)), 1.2F);
    }

    @Override
    public ResourceLocation getTextureLocation(DragonEntity entity) {
        return TEXTURES[entity.getVariant()];
    }

    @Override
    protected void scale(DragonEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.4F, 1.4F, 1.4F);
    }
}
