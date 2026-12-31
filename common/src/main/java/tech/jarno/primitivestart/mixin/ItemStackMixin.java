package tech.jarno.primitivestart.mixin;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.ModTags;
import tech.jarno.primitivestart.item.ModTiers;

/**
 * Adds the "copper" harvest level that 1.20.1 has no room for between stone and iron: blocks in
 * {@code #primitivestart:needs_copper_tool} do not drop for a pickaxe (or other digger) below iron: wood, stone, gold, bone.
 * <p>
 * It takes a "yes" away from such diggers (see {@link ModTiers#isBelowCopperTier}). Other tools, like those
 * of Tinkers' Construct, keep their own answer; on Forge the TierSortingRegistry holds them to the same rule.
 * Copper pickaxes of other mods ({@code #primitivestart:copper_pickaxes}) can be stone level, and get a "yes".
 * Works for Forge (whose ItemStack method is patched but keeps this name) and Fabric.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "isCorrectToolForDrops", at = @At("RETURN"), cancellable = true)
    private void primitivestart$requireCopperTier(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!state.is(ModTags.NEEDS_COPPER_TOOL)) {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;
        if (stack.is(ModTags.COPPER_PICKAXES)) {
            // As good as reinforced, which can't mine what needs iron or diamond either
            if (!cir.getReturnValueZ() && state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                    && !state.is(BlockTags.NEEDS_IRON_TOOL) && !state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
                cir.setReturnValue(true);
            }
        } else if (cir.getReturnValueZ() && ModTiers.isBelowCopperTier(stack)) {
            cir.setReturnValue(false);
        }
    }
}
