package com.drakaris.client;

import com.drakaris.Drakaris;
import com.drakaris.entity.DragonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Modelo de wyvern/dragão feito de caixas (sem dependências externas). Textura 128x128. */
public class DragonModel extends EntityModel<DragonEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Drakaris.MODID, "dragon"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart neck1;
    private final ModelPart neck2;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart legR;
    private final ModelPart legL;
    private final ModelPart wingR;
    private final ModelPart wingL;

    public DragonModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.neck1 = body.getChild("neck1");
        this.neck2 = neck1.getChild("neck2");
        this.head = neck2.getChild("head");
        this.jaw = head.getChild("jaw");
        this.tail1 = body.getChild("tail1");
        this.tail2 = tail1.getChild("tail2");
        this.tail3 = tail2.getChild("tail3");
        this.legR = body.getChild("leg_r");
        this.legL = body.getChild("leg_l");
        this.wingR = body.getChild("wing_r");
        this.wingL = body.getChild("wing_l");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();

        // Corpo + espinhos nas costas
        PartDefinition bodyDef = rootDef.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -5.0F, -9.0F, 10.0F, 10.0F, 18.0F)
                        .texOffs(80, 46).addBox(-0.5F, -7.0F, -7.0F, 1.0F, 2.0F, 2.0F)
                        .texOffs(80, 46).addBox(-0.5F, -7.0F, -3.0F, 1.0F, 2.0F, 2.0F)
                        .texOffs(80, 46).addBox(-0.5F, -7.0F, 1.0F, 1.0F, 2.0F, 2.0F)
                        .texOffs(80, 46).addBox(-0.5F, -7.0F, 5.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));

        // Pescoço e cabeça
        PartDefinition neck1Def = bodyDef.addOrReplaceChild("neck1", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-3.0F, -3.0F, -8.0F, 6.0F, 6.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, -8.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition neck2Def = neck1Def.addOrReplaceChild("neck2", CubeListBuilder.create()
                        .texOffs(30, 30).addBox(-2.5F, -2.5F, -7.0F, 5.0F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.5F, 0.0F, 0.0F));
        PartDefinition headDef = neck2Def.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(90, 30).addBox(-3.5F, -3.0F, -6.0F, 7.0F, 6.0F, 6.0F)
                        .texOffs(0, 46).addBox(-2.5F, -1.0F, -11.0F, 5.0F, 3.0F, 5.0F)
                        .texOffs(0, 96).addBox(-3.5F, -4.0F, -0.5F, 1.0F, 1.0F, 5.0F)
                        .texOffs(0, 96).addBox(2.5F, -4.0F, -0.5F, 1.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.15F, 0.0F, 0.0F));
        headDef.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(22, 46).addBox(-2.5F, 0.0F, -9.0F, 5.0F, 1.0F, 8.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));

        // Cauda
        PartDefinition tail1Def = bodyDef.addOrReplaceChild("tail1", CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 5.0F, 8.0F),
                PartPose.offset(0.0F, 1.0F, 9.0F));
        PartDefinition tail2Def = tail1Def.addOrReplaceChild("tail2", CubeListBuilder.create()
                        .texOffs(60, 14).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 8.0F));
        tail2Def.addOrReplaceChild("tail3", CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 8.0F));

        // Pernas traseiras
        bodyDef.addOrReplaceChild("leg_r", CubeListBuilder.create()
                        .texOffs(60, 46).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F),
                PartPose.offset(-4.5F, 3.0F, 5.0F));
        bodyDef.addOrReplaceChild("leg_l", CubeListBuilder.create()
                        .texOffs(60, 46).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F),
                PartPose.offset(4.5F, 3.0F, 5.0F));

        // Asas (osso + membrana)
        bodyDef.addOrReplaceChild("wing_r", CubeListBuilder.create()
                        .texOffs(0, 90).addBox(-24.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F)
                        .texOffs(0, 64).addBox(-22.0F, 0.0F, 1.0F, 22.0F, 1.0F, 16.0F),
                PartPose.offset(-5.0F, -3.0F, -3.0F));
        bodyDef.addOrReplaceChild("wing_l", CubeListBuilder.create()
                        .texOffs(0, 90).addBox(0.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F)
                        .texOffs(0, 64).addBox(0.0F, 0.0F, 1.0F, 22.0F, 1.0F, 16.0F),
                PartPose.offset(5.0F, -3.0F, -3.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(DragonEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        boolean flying = !entity.onGround() && !entity.isInWater();

        // Cabeça acompanha o olhar, distribuído entre pescoço e cabeça
        float yaw = netHeadYaw * Mth.DEG_TO_RAD;
        float pitch = headPitch * Mth.DEG_TO_RAD;
        neck1.xRot = -0.6F + Mth.sin(ageInTicks * 0.05F) * 0.03F;
        neck1.yRot = yaw * 0.3F;
        neck2.xRot = 0.5F;
        neck2.yRot = yaw * 0.3F;
        head.xRot = 0.15F + pitch * 0.8F;
        head.yRot = yaw * 0.4F;
        jaw.xRot = entity.isBreathing() ? 0.7F : 0.05F + Mth.sin(ageInTicks * 0.07F) * 0.03F;

        // Cauda balança
        float wag = Mth.cos(ageInTicks * 0.1F) * 0.08F + Mth.cos(limbSwing * 0.3F) * 0.25F * limbSwingAmount;
        tail1.yRot = wag;
        tail2.yRot = wag * 1.3F;
        tail3.yRot = wag * 1.6F;
        tail1.xRot = flying ? 0.1F : 0.0F;

        // Pernas
        if (flying) {
            legR.xRot = 0.9F;
            legL.xRot = 0.9F;
        } else {
            float walk = Mth.cos(limbSwing * 0.6662F) * 1.0F * limbSwingAmount;
            legR.xRot = walk;
            legL.xRot = -walk;
        }

        // Asas: batem forte voando, descansam parado
        float flap = flying
                ? Mth.sin(ageInTicks * 0.45F) * 0.9F
                : Mth.sin(ageInTicks * 0.08F) * 0.08F + 0.35F;
        wingR.zRot = -flap;
        wingL.zRot = flap;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
