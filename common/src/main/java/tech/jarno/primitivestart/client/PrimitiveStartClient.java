package tech.jarno.primitivestart.client;

import net.blay09.mods.balm.api.client.module.BalmClientModule;
import net.blay09.mods.balm.api.client.rendering.BalmRenderers;
import net.minecraft.resources.ResourceLocation;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.client.renderer.BoneArrowRenderer;
import tech.jarno.primitivestart.entity.ModEntities;

public class PrimitiveStartClient implements BalmClientModule {

    @Override
    public ResourceLocation getId() {
        return PrimitiveStart.id("client");
    }

    @Override
    public void registerRenderers(BalmRenderers renderers) {
        renderers.registerEntityRenderer(() -> ModEntities.boneArrow.get(),
                context -> new BoneArrowRenderer(context, PrimitiveStart.id("textures/entity/bone_arrow.png")));
        renderers.registerEntityRenderer(() -> ModEntities.reinforcedBoneArrow.get(),
                context -> new BoneArrowRenderer(context, PrimitiveStart.id("textures/entity/reinforced_bone_arrow.png")));
        renderers.registerEntityRenderer(() -> ModEntities.platedBoneArrow.get(),
                context -> new BoneArrowRenderer(context, PrimitiveStart.id("textures/entity/plated_bone_arrow.png")));
    }
}
