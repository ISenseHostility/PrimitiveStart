package tech.jarno.primitivestart.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.item.BoneShieldItem;

/**
 * With an axe in the main hand and a shield in the other, using a log raises the shield and only strips the log while
 * sneaking. Every loader only checks for {@code minecraft:shield} there, so add the bone shield.
 */
@Mixin(AxeItem.class)
public abstract class AxeItemMixin {

    @Inject(method = "playerHasShieldUseIntent", at = @At("RETURN"), cancellable = true)
    private static void primitivestart$raiseBoneShield(UseOnContext context, CallbackInfoReturnable<Boolean> cir) {
        Player player = context.getPlayer();
        if (!cir.getReturnValueZ() && player != null && context.getHand() == InteractionHand.MAIN_HAND
                && player.getOffhandItem().getItem() instanceof BoneShieldItem && !player.isSecondaryUseActive()) {
            cir.setReturnValue(true);
        }
    }
}
