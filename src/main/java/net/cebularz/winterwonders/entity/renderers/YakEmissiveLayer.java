package net.cebularz.winterwonders.entity.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.cebularz.winterwonders.WinterWonders;
import net.cebularz.winterwonders.entity.custom.YakEntity;
import net.cebularz.winterwonders.entity.models.YakModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class YakEmissiveLayer extends RenderLayer<YakEntity, YakModel> {
    private static final ResourceLocation EMBERS =
            new ResourceLocation(WinterWonders.MOD_ID, "textures/entity/yak/yak_emissive.png");

    public YakEmissiveLayer(RenderLayerParent<YakEntity, YakModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, YakEntity yak,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (yak.isInvisible() || !yak.isHearthActive()) return;

        YakModel model = getParentModel();
        float brightness = 0.62F + 0.38F * model.getBreath();
        model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.entityTranslucentEmissive(EMBERS, false)),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, brightness, brightness, brightness, 1.0F);
    }
}
