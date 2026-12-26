package tech.jarno.primitivestart.client;

import net.blay09.mods.balm.api.client.module.BalmClientModule;
import net.blay09.mods.balm.api.client.rendering.BalmRenderers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.client.renderer.BoneArrowRenderer;
import tech.jarno.primitivestart.entity.ModEntities;

public class PrimitiveStartClient implements BalmClientModule {

    /** Item property the bone shield's model asks for. Every loader has its own way to register it. */
    public static final ResourceLocation BLOCKING = ResourceLocation.withDefaultNamespace("blocking");

    @Override
    public ResourceLocation getId() {
        return PrimitiveStart.id("client");
    }

    /** Same as for vanilla's shield: the item model switches to its raised pose while its holder uses it. */
    public static float isBlocking(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity holder, int seed) {
        return holder != null && holder.isUsingItem() && holder.getUseItem() == stack ? 1.0F : 0.0F;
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
