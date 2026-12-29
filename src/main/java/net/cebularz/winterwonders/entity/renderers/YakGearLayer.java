package net.cebularz.winterwonders.entity.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.cebularz.winterwonders.WinterWonders;
import net.cebularz.winterwonders.entity.custom.YakEntity;
import net.cebularz.winterwonders.entity.models.YakModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;

public class YakGearLayer extends RenderLayer<YakEntity, YakModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(WinterWonders.MOD_ID, "yak"), "gear");
    private static final ResourceLocation TEXTURE = new ResourceLocation(WinterWonders.MOD_ID, "textures/entity/yak/gear.png");
    private final ModelPart gear;

    public YakGearLayer(RenderLayerParent<YakEntity, YakModel> parent, ModelPart gear) {
        super(parent);
        this.gear = gear;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var packs = CubeListBuilder.create();
        for (int side : new int[]{-1, 1}) {
            packs.texOffs(0, 100).addBox(side * 11.16F - 2, -16.6F, -11, 4, 7, 9);
            for (int z : new int[]{-10, -4}) {
                packs.texOffs(28, 100).addBox(side * 8.9F - 0.5F, -22, z, 1, 6, 1);
            }
        }
        root.addOrReplaceChild("packs", packs, PartPose.ZERO);
        root.addOrReplaceChild("seat", CubeListBuilder.create()
                .texOffs(0, 120).addBox(-7, -21.25F, 1, 14, 1.5F, 10), PartPose.ZERO);
        for (DyeColor color : DyeColor.values()) {
            int id = color.getId();
            root.addOrReplaceChild("carpet_" + id, CubeListBuilder.create()
                    .texOffs(id % 4 * 60, id / 4 * 24).addBox(-8, -20, 0, 16, 9, 13, new CubeDeformation(0.18F)), PartPose.ZERO);
        }
        for (String metal : new String[]{"iron", "gold"}) {
            int u = metal.equals("gold") ? 56 : 40;
            root.addOrReplaceChild(metal, CubeListBuilder.create().texOffs(u, 100)
                    .addBox(-2.5F, -4, 0, 5, 10, 0), PartPose.ZERO);
            root.addOrReplaceChild(metal + "_solid", CubeListBuilder.create().texOffs(u, 112)
                    .addBox(-1.5F, -2, 0, 3, 8, 0), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, YakEntity yak, float swing,
                       float amount, float partial, float age, float yaw, float pitch) {
        if (yak.isInvisible() || (!yak.hasChest() && !yak.isSaddled() && yak.carpetColor() < 0 && yak.ornament().isEmpty())) return;
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        int overlay = LivingEntityRenderer.getOverlayCoords(yak, 0);
        ModelPart body = getParentModel().root();
        pose.pushPose();
        body.translateAndRotate(pose);
        if (yak.hasChest()) gear.getChild("packs").render(pose, vertices, light, overlay);
        if (yak.carpetColor() >= 0) gear.getChild("carpet_" + yak.carpetColor()).render(pose, vertices, light, overlay);
        if (yak.isSaddled()) gear.getChild("seat").render(pose, vertices, light, overlay);
        if (!yak.ornament().isEmpty()) {
            ModelPart head = body.getChild("head");
            head.translateAndRotate(pose);
            String metal = yak.ornament().is(Items.GOLD_NUGGET) ? "gold" : "iron";
            boolean solid = yak.hasSolidHorns();
            for (String side : new String[]{"left", "right"}) {
                pose.pushPose();
                ModelPart horn = head.getChild(side + (solid ? "_solid_horn" : "_horn"));
                horn.translateAndRotate(pose);
                horn.getChild(side + "_bell").translateAndRotate(pose);
                if (!solid) pose.translate(side.equals("left") ? 0.15625F : -0.15625F, 0, 0);
                gear.getChild(solid ? metal + "_solid" : metal).render(pose, vertices, light, overlay);
                pose.popPose();
            }
        }
        pose.popPose();
    }
}
