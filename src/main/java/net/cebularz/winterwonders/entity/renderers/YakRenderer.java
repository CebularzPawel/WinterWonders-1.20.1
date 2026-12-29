package net.cebularz.winterwonders.entity.renderers;

import net.cebularz.winterwonders.WinterWonders;
import net.cebularz.winterwonders.entity.custom.YakEntity;
import net.cebularz.winterwonders.entity.models.YakModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class YakRenderer extends MobRenderer<YakEntity, YakModel> {
    private static final ResourceLocation BROWN = new ResourceLocation(WinterWonders.MOD_ID, "textures/entity/yak/yak_brown.png");
    private static final ResourceLocation HONEY = new ResourceLocation(WinterWonders.MOD_ID, "textures/entity/yak/yak_honey.png");

    public YakRenderer(EntityRendererProvider.Context context) {
        super(context, new YakModel(context.bakeLayer(YakModel.YAK_LAYER)), 0.8F);
        addLayer(new YakEmissiveLayer(this));
        addLayer(new YakGearLayer(this, context.bakeLayer(YakGearLayer.LAYER)));
    }

    @Override
    public ResourceLocation getTextureLocation(YakEntity yak) {
        return yak.hasHoneyCoat() ? HONEY : BROWN;
    }
}
