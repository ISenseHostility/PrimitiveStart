package tech.jarno.primitivestart.mixin;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.ModTags;

/**
 * Lets the pickaxes in {@code #primitivestart:copper_pickaxes} harvest {@code #primitivestart:needs_copper_tool}. 1.21.1
 * has no copper tier, so the ones other mods add can be held to {@code #minecraft:incorrect_for_stone_tool}, which
 * keeps every stone tool away from those blocks. The reinforced tier's own limits still count.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "isCorrectToolForDrops", at = @At("RETURN"), cancellable = true)
    private void primitivestart$copperPickaxesMineIron(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && state.is(ModTags.NEEDS_COPPER_TOOL) && state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                && !state.is(ModTags.INCORRECT_FOR_REINFORCED_TOOL) && ((ItemStack) (Object) this).is(ModTags.COPPER_PICKAXES)) {
            cir.setReturnValue(true);
        }
    }
}
