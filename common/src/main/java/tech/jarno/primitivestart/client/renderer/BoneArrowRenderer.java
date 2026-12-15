package tech.jarno.primitivestart.client.renderer;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import tech.jarno.primitivestart.entity.BoneArrow;

public class BoneArrowRenderer extends ArrowRenderer<BoneArrow> {

    private final ResourceLocation texture;

    public BoneArrowRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
        super(context);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(BoneArrow entity) {
        return texture;
    }
}
