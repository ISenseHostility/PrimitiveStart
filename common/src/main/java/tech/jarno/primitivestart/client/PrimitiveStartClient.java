package tech.jarno.primitivestart.client;

import net.blay09.mods.balm.client.platform.module.BalmClientModule;
import net.blay09.mods.balm.client.renderer.entity.BalmEntityRendererRegistrar;
import net.minecraft.resources.Identifier;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.client.renderer.BoneArrowRenderer;
import tech.jarno.primitivestart.entity.ModEntities;

public class PrimitiveStartClient implements BalmClientModule {

    @Override
    public Identifier getId() {
        return PrimitiveStart.id("client");
    }

    @Override
    public void registerEntityRenderers(BalmEntityRendererRegistrar entityRenderers) {
        entityRenderers.register(ModEntities.boneArrow,
                context -> new BoneArrowRenderer(context, PrimitiveStart.id("textures/entity/bone_arrow.png")));
        entityRenderers.register(ModEntities.reinforcedBoneArrow,
                context -> new BoneArrowRenderer(context, PrimitiveStart.id("textures/entity/reinforced_bone_arrow.png")));
        entityRenderers.register(ModEntities.platedBoneArrow,
                context -> new BoneArrowRenderer(context, PrimitiveStart.id("textures/entity/plated_bone_arrow.png")));
    }
}
