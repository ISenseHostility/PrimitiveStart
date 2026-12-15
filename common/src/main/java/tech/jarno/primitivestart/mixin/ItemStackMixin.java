package tech.jarno.primitivestart.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.ModTags;
import tech.jarno.primitivestart.item.ModTiers;

/**
 * Adds the "copper" harvest level that 1.20.1 has no room for between stone and iron:
 * blocks in {@code #primitivestart:needs_copper_tool} only drop when mined with a reinforced,
 * plated or iron-and-up tool. Works for Forge (whose ItemStack method is patched but keeps this name) and Fabric.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "isCorrectToolForDrops", at = @At("RETURN"), cancellable = true)
    private void primitivestart$requireCopperTier(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && state.is(ModTags.NEEDS_COPPER_TOOL) && !ModTiers.isCopperTierOrBetter((ItemStack) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
