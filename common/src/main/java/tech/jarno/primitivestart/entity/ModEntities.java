package tech.jarno.primitivestart.entity;

import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.entity.BalmEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import tech.jarno.primitivestart.PrimitiveStart;

public final class ModEntities {

    public static DeferredObject<EntityType<BoneArrow>> boneArrow;
    public static DeferredObject<EntityType<BoneArrow>> reinforcedBoneArrow;
    public static DeferredObject<EntityType<BoneArrow>> platedBoneArrow;

    private ModEntities() {
    }

    public static void initialize(BalmEntities entities) {
        boneArrow = registerArrow(entities, "bone_arrow");
        reinforcedBoneArrow = registerArrow(entities, "reinforced_bone_arrow");
        platedBoneArrow = registerArrow(entities, "plated_bone_arrow");
    }

    private static DeferredObject<EntityType<BoneArrow>> registerArrow(BalmEntities entities, String name) {
        // Same settings as the vanilla arrow
        return entities.registerEntity(PrimitiveStart.id(name), EntityType.Builder.<BoneArrow>of(BoneArrow::new, MobCategory.MISC)
                .sized(0.5F, 0.5F)
                .eyeHeight(0.13F)
                .clientTrackingRange(4)
                .updateInterval(20));
    }
}
