package net.cebularz.winterwonders.entity.models;

import net.cebularz.winterwonders.WinterWonders;
import net.cebularz.winterwonders.entity.custom.YakEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class YakModel extends HierarchicalModel<YakEntity> {
    public static final ModelLayerLocation YAK_LAYER =
            new ModelLayerLocation(new ResourceLocation(WinterWonders.MOD_ID, "yak"), "main");
    private final ModelPart yak;
    private final ModelPart coat;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private float breath;

    public YakModel(ModelPart root) {
        super(RenderType::entityCutout);
        yak = root.getChild("yak");
        coat = yak.getChild("coat");
        head = yak.getChild("head");
        tail = yak.getChild("tail");
        leftFrontLeg = yak.getChild("left_front_leg");
        rightFrontLeg = yak.getChild("right_front_leg");
        leftHindLeg = yak.getChild("left_hind_leg");
        rightHindLeg = yak.getChild("right_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition yak = mesh.getRoot().addOrReplaceChild("yak", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        yak.addOrReplaceChild("coat", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8, -20, -8, 16, 15, 22)
                .texOffs(0, 37).addBox(-9, -22, -13, 18, 18, 13)
                .texOffs(0, 92).addBox(-8, -9.75F, -12.5F, 16, 3, 26, new CubeDeformation(-0.15F)),
                PartPose.ZERO);
        yak.addOrReplaceChild("mane", CubeListBuilder.create()
                .texOffs(0, 68).addBox(-9.5F, -4.5F, -7, 19, 10, 14),
                PartPose.offsetAndRotation(0, -21, -6.5F, 15 * Mth.DEG_TO_RAD, 0, 0));
        yak.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(82, 55).addBox(-1, -1, 0, 2, 2, 11)
                .texOffs(91, 51).addBox(-1, -1, 11, 2, 2, 2),
                PartPose.offset(0, -19, 14));
        yak.addOrReplaceChild("saddle", CubeListBuilder.create()
                .texOffs(66, 70).addBox(-8, 0, -6.5F, 16, 9, 13, new CubeDeformation(0.18F)),
                PartPose.offset(0, -20, 6.5F));

        PartDefinition head = yak.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(76, 21).addBox(-6, -5, -9.5F, 12, 12, 10)
                .texOffs(49, 41).addBox(-4, 2, -13.5F, 8, 5, 4)
                .texOffs(76, 0).addBox(-7, -7, -10.5F, 14, 10, 11),
                PartPose.offset(0, -17, -11));
        addSide(yak, head, "left", 1);
        addSide(yak, head, "right", -1);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addSide(PartDefinition yak, PartDefinition head, String side, int sign) {
        CubeListBuilder leg = CubeListBuilder.create().texOffs(62, 53).addBox(-2.5F, 0, -2.5F, 5, 10, 5);
        yak.addOrReplaceChild(side + "_front_leg", leg, PartPose.offset(sign * 5, -10, -8));
        yak.addOrReplaceChild(side + "_hind_leg", leg, PartPose.offset(sign * 5, -10, 9.5F));
        head.addOrReplaceChild(side + "_ear", CubeListBuilder.create()
                .texOffs(93, 43).addBox(sign > 0 ? 0 : -5, -1.5F, -0.5F, 5, 3, 1),
                PartPose.offset(sign * 5.5F, 0, -3));
        head.addOrReplaceChild(side + "_beard", CubeListBuilder.create()
                .texOffs(sign > 0 ? 73 : 83, 43).addBox(sign > 0 ? 0 : -5, -1.5F, 0, 5, 7, 0),
                PartPose.offsetAndRotation(0, 7, -9, 0, -sign * 28 * Mth.DEG_TO_RAD, 0));

        PartDefinition flatHorn = head.addOrReplaceChild(side + "_horn", CubeListBuilder.create()
                .texOffs(sign > 0 ? 2 : 54, 4).addBox(sign > 0 ? -1 : -9, -16, 0, 10, 18, 0),
                PartPose.offsetAndRotation(sign * 5.5F, -2, -6, -7 * Mth.DEG_TO_RAD, -sign * 22 * Mth.DEG_TO_RAD, 0));
        flatHorn.addOrReplaceChild(side + "_bell", CubeListBuilder.create()
                .texOffs(sign > 0 ? 76 : 110, 21).addBox(sign > 0 ? 0 : -5, -4, 0, 5, 10, 0),
                PartPose.offset(0, 0, -0.125F));
        PartDefinition solidHorn = head.addOrReplaceChild(side + "_solid_horn", CubeListBuilder.create()
                .texOffs(116, 94).addBox(-1.5F, -15, -1.5F, 3, 16, 3),
                PartPose.offsetAndRotation(sign * 6, -2, -6, -6 * Mth.DEG_TO_RAD, 0, sign * 21 * Mth.DEG_TO_RAD));
        solidHorn.addOrReplaceChild(side + "_bell", CubeListBuilder.create()
                .texOffs(108, 94).addBox(-1.5F, -2, 0, 3, 8, 0),
                PartPose.offsetAndRotation(0, -1.5F, -1.625F, 0, 0, -sign * 21 * Mth.DEG_TO_RAD));
    }

    @Override
    public ModelPart root() {
        return yak;
    }

    public float getBreath() {
        return breath;
    }

    @Override
    public void setupAnim(YakEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        yak.getAllParts().forEach(ModelPart::resetPose);
        if (entity.isSheared()) {
            coat.yScale = 0.8F;
            coat.y = -4.0F;
            head.getChild("left_beard").yScale = head.getChild("right_beard").yScale = 0.5F;
        }
        breath = 0.5F + 0.5F * Mth.sin(ageInTicks * 0.09F);
        float lift = 0.4F * breath;
        yak.y -= lift;
        leftFrontLeg.y += lift;
        rightFrontLeg.y += lift;
        leftHindLeg.y += lift;
        rightHindLeg.y += lift;

        float stride = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
        leftFrontLeg.xRot = rightHindLeg.xRot = stride;
        rightFrontLeg.xRot = leftHindLeg.xRot = -stride;
        head.yRot = Mth.clamp(netHeadYaw, -24, 24) * Mth.DEG_TO_RAD;
        float grazing = entity.getGrazeAmount(ageInTicks - entity.tickCount);
        float pitch = 8.5F - 3.0F * breath + Mth.clamp(headPitch, -12, 18);
        head.y += 3.0F * grazing;
        head.xRot = Mth.lerp(grazing, pitch, 44.0F + 3.0F * Mth.sin(ageInTicks * 0.75F)) * Mth.DEG_TO_RAD;
        tail.xRot = -79 * Mth.DEG_TO_RAD;
        tail.zRot = 0.14F * Mth.sin(ageInTicks * 0.12F) + 0.16F * stride;

        yak.getChild("saddle").visible = entity.showsTack() && entity.carpetColor() < 0;
        boolean showBell = entity.showsTack() && entity.ornament().isEmpty();
        showHorn("left", entity.hasSolidHorns(), showBell);
        showHorn("right", entity.hasSolidHorns(), showBell);
    }

    private void showHorn(String side, boolean solid, boolean showBell) {
        ModelPart flatHorn = head.getChild(side + "_horn");
        ModelPart solidHorn = head.getChild(side + "_solid_horn");
        flatHorn.visible = !solid;
        solidHorn.visible = solid;
        (solid ? solidHorn : flatHorn).getChild(side + "_bell").visible = showBell;
    }
}
