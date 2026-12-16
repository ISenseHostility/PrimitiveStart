package tech.jarno.primitivestart.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import tech.jarno.primitivestart.entity.BoneArrow;

import java.util.function.Supplier;

/** Bone, reinforced and plated arrows. Each one spawns its own entity type with its own base damage. */
public class BoneArrowItem extends ArrowItem {

    private final Supplier<EntityType<BoneArrow>> entityType;
    private final double damage;

    public BoneArrowItem(Properties properties, Supplier<EntityType<BoneArrow>> entityType, double damage) {
        super(properties);
        this.entityType = entityType;
        this.damage = damage;
    }

    /** Fired from a bow or crossbow. */
    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        BoneArrow arrow = new BoneArrow(entityType.get(), shooter, level, ammo.copyWithCount(1), weapon);
        arrow.setBaseDamage(damage);
        return arrow;
    }

    /** Fired from a dispenser. ArrowItem's default would shoot a vanilla arrow. */
    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        BoneArrow arrow = new BoneArrow(entityType.get(), position.x(), position.y(), position.z(), level, stack.copyWithCount(1), null);
        arrow.setBaseDamage(damage);
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }
}
