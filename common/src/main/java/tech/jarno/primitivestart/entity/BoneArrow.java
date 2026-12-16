package tech.jarno.primitivestart.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import tech.jarno.primitivestart.item.ModItems;

/** Shared entity class for the bone, reinforced and plated arrows; the entity type tells them apart. */
public class BoneArrow extends AbstractArrow {

    public BoneArrow(EntityType<? extends BoneArrow> entityType, Level level) {
        super(entityType, level);
    }

    public BoneArrow(EntityType<? extends BoneArrow> entityType, LivingEntity shooter, Level level, ItemStack pickupItem, @Nullable ItemStack weapon) {
        super(entityType, shooter, level, pickupItem, weapon);
    }

    public BoneArrow(EntityType<? extends BoneArrow> entityType, double x, double y, double z, Level level, ItemStack pickupItem, @Nullable ItemStack weapon) {
        super(entityType, x, y, z, level, pickupItem, weapon);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        EntityType<?> type = getType();
        if (type == ModEntities.platedBoneArrow.value()) {
            return ModItems.platedBoneArrow.createStack();
        } else if (type == ModEntities.reinforcedBoneArrow.value()) {
            return ModItems.reinforcedBoneArrow.createStack();
        }
        return ModItems.boneArrow.createStack();
    }
}
