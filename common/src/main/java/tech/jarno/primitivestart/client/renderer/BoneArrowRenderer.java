package tech.jarno.primitivestart.client.renderer;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;
import tech.jarno.primitivestart.entity.BoneArrow;

/** Renders a bone arrow like a vanilla arrow, with its own texture. */
public class BoneArrowRenderer extends ArrowRenderer<BoneArrow, ArrowRenderState> {

    private final Identifier texture;

    public BoneArrowRenderer(EntityRendererProvider.Context context, Identifier texture) {
        super(context);
        this.texture = texture;
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }

    @Override
    protected Identifier getTextureLocation(ArrowRenderState state) {
        return texture;
    }
}
