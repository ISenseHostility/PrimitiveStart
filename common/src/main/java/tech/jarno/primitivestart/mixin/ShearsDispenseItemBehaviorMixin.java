package tech.jarno.primitivestart.mixin;

import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.ModEvents;

/**
 * Dispensers with shears, vanilla's or the mod's, also pluck birds. Hooked in after the dispenser looked for a beehive or
 * an animal to shear and right before it checks whether that worked, so a plucked bird wears the shears out like a sheep.
 */
@Mixin(ShearsDispenseItemBehavior.class)
public abstract class ShearsDispenseItemBehaviorMixin extends OptionalDispenseItemBehavior {

    @Inject(method = "execute", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/dispenser/ShearsDispenseItemBehavior;isSuccess()Z"))
    private void primitivestart$pluckBirds(BlockSource source, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (!isSuccess() && ModEvents.pluckFromDispenser(source.getLevel(), source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING)))) {
            setSuccess(true);
        }
    }
}
