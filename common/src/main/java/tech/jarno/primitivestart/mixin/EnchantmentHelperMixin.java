package tech.jarno.primitivestart.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import tech.jarno.primitivestart.item.BoneArrowItem;

/**
 * Infinity is data-driven in 1.21: its {@code ammo_use} effect only matches {@code minecraft:arrow}. When a bow works out
 * how much ammo a shot uses, the enchantments check a plain arrow in place of a bone arrow, so an Infinity bow doesn't
 * use up bone arrows (and they can't be picked up again), the same as vanilla arrows. Every loader goes through here:
 * vanilla's {@code ProjectileWeaponItem#useAmmo} calls it, and Forge and NeoForge only skip it when
 * {@code ArrowItem#isInfinite} returns true (false by default).
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @ModifyVariable(method = "processAmmoUse", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static ItemStack primitivestart$boneArrowsCountAsArrows(ItemStack ammo) {
        return ammo.getItem() instanceof BoneArrowItem ? new ItemStack(Items.ARROW, ammo.getCount()) : ammo;
    }
}
