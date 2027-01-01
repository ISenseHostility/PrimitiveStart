package tech.jarno.primitivestart.mixin;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.ShearDispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.ModEvents;

/**
 * Dispensers with shears, vanilla's or the mod's, also pluck birds when there was no beehive and no animal to shear. Since
 * Minecraft 26.4 a dispenser behaviour returns its result and has another name.
 */
@Mixin(ShearDispenseBehavior.class)
public abstract class ShearsDispenseItemBehaviorMixin {

    @Inject(method = "execute", at = @At("RETURN"), cancellable = true)
    private void primitivestart$pluckBirds(BlockSource source, ItemStack stack, CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir) {
        if (cir.getReturnValue() instanceof DispenseBehavior.DispenseResult.Failure
                && ModEvents.pluckFromDispenser(source.level(), source.pos().relative(source.state().getValue(DispenserBlock.FACING)))) {
            // The same wear as for a sheep
            stack.hurtAndBreak(1, source.level(), null, item -> {
            });
            cir.setReturnValue(DispenseBehavior.DispenseResult.success(stack));
        }
    }
}
