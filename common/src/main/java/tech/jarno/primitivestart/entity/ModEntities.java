package tech.jarno.primitivestart.entity;

import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistrar;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {

    public static Holder<EntityType<BoneArrow>> boneArrow;
    public static Holder<EntityType<BoneArrow>> reinforcedBoneArrow;
    public static Holder<EntityType<BoneArrow>> platedBoneArrow;

    private ModEntities() {
    }

    public static void initialize(BalmEntityTypeRegistrar entityTypes) {
        boneArrow = registerArrow(entityTypes, "bone_arrow");
        reinforcedBoneArrow = registerArrow(entityTypes, "reinforced_bone_arrow");
        platedBoneArrow = registerArrow(entityTypes, "plated_bone_arrow");
    }

    private static Holder<EntityType<BoneArrow>> registerArrow(BalmEntityTypeRegistrar entityTypes, String name) {
        // Same settings as the vanilla arrow
        return entityTypes.<BoneArrow>register(name, () -> EntityType.Builder.<BoneArrow>of(BoneArrow::new, MobCategory.MISC)
                .noLootTable()
                .sized(0.5F, 0.5F)
                .eyeHeight(0.13F)
                .clientTrackingRange(4)
                .updateInterval(20)).asHolder();
    }
}
