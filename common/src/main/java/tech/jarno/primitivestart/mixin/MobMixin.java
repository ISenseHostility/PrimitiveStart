package tech.jarno.primitivestart.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.primitivestart.item.BoneShieldItem;

/**
 * Mobs with an axe, like vindicators, have a chance to disable a shield, but on 1.20.1 every loader only lets them
 * disable {@code minecraft:shield}. This does the same for the bone shield.
 */
@Mixin(Mob.class)
public abstract class MobMixin {

    @Inject(method = "maybeDisableShield", at = @At("HEAD"))
    private void primitivestart$disableBoneShield(Player player, ItemStack axe, ItemStack shield, CallbackInfo ci) {
        if (axe.getItem() instanceof AxeItem && shield.getItem() instanceof BoneShieldItem) {
            Mob self = (Mob) (Object) this;
            float chance = 0.25F + EnchantmentHelper.getBlockEfficiency(self) * 0.05F;
            if (self.getRandom().nextFloat() < chance) {
                player.getCooldowns().addCooldown(shield.getItem(), 100);
                self.level().broadcastEntityEvent(player, (byte) 30);
            }
        }
    }
}
