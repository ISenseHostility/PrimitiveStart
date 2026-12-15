package tech.jarno.primitivestart.mixin;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.PrimitiveStart;

/**
 * "Punching trees no longer works": logs require the correct tool (an axe) to drop anything.
 * Going through vanilla's harvest rules means no drops and the slow "wrong tool" mining speed,
 * identical on every loader and visible to other mods that ask whether a block is harvestable.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {

    @Inject(method = "requiresCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
    private void primitivestart$requireAxeForLogs(CallbackInfoReturnable<Boolean> cir) {
        if (((BlockState) (Object) this).is(BlockTags.LOGS) && PrimitiveStart.config().requireAxeForLogs) {
            cir.setReturnValue(true);
        }
    }
}
