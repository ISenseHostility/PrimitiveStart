package tech.jarno.primitivestart.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.primitivestart.ModEvents;

/**
 * Sticks from leaves. {@code playerDestroy} only runs once a player's break went through (see
 * {@link ModEvents#dropStickFromLeaves}). Minecraft 26.1 and 26.2 pass it a Level and a Player.
 */
@Mixin(Block.class)
public abstract class BlockMixin {

    @Inject(method = "playerDestroy", at = @At("HEAD"))
    private void primitivestart$dropStickFromLeaves(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool, CallbackInfo ci) {
        ModEvents.dropStickFromLeaves(level, player, pos, state);
    }
}
