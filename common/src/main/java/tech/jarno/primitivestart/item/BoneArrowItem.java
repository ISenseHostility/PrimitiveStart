package tech.jarno.primitivestart.item;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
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

    @Override
    public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity shooter) {
        BoneArrow arrow = new BoneArrow(entityType.get(), shooter, level);
        arrow.setBaseDamage(damage);
        return arrow;
    }

    /** Used by the dispenser behaviour. */
    public AbstractArrow createArrow(Level level, double x, double y, double z) {
        BoneArrow arrow = new BoneArrow(entityType.get(), x, y, z, level);
        arrow.setBaseDamage(damage);
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }

    /**
     * An Infinity bow doesn't use up bone arrows, the same as vanilla arrows. This overrides Forge's
     * {@code ArrowItem#isInfinite} (also on NeoForge 1.20.1), which only accepts the vanilla arrow class.
     * Vanilla has no such method, so on Fabric {@code BowItemMixin} does the same.
     */
    @SuppressWarnings("unused")
    public boolean isInfinite(ItemStack stack, ItemStack bow, Player player) {
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, bow) > 0;
    }
}
