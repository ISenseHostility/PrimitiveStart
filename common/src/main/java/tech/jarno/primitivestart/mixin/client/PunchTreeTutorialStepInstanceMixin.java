package tech.jarno.primitivestart.mixin.client;

import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.tutorial.PunchTreeTutorialStepInstance;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.primitivestart.ModTags;
import tech.jarno.primitivestart.client.SticksTutorial;

/**
 * "Destroy the tree" becomes "Break the leaves". The progress bar follows leaves, and the step is done once the player
 * has a stick: not every leaf block drops one. Chopping a log with an axe still completes it like in vanilla.
 */
@Mixin(PunchTreeTutorialStepInstance.class)
public abstract class PunchTreeTutorialStepInstanceMixin {

    @Shadow
    @Final
    private static Component TITLE;

    @Shadow
    @Final
    private Tutorial tutorial;

    @Shadow
    @Nullable
    private TutorialToast toast;

    @Shadow
    private int resetCount;

    @Redirect(method = "tick", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/tutorial/PunchTreeTutorialStepInstance;TITLE:Lnet/minecraft/network/chat/Component;"))
    private Component primitivestart$breakLeaves() {
        return SticksTutorial.isActive() ? Component.translatable("tutorial.primitivestart.break_leaves.title") : TITLE;
    }

    @Inject(method = "onDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void primitivestart$followLeaves(ClientLevel level, BlockPos pos, BlockState state, float percent, CallbackInfo ci) {
        LocalPlayer player = tutorial.getMinecraft().player;
        if (!SticksTutorial.isActive() || player == null) {
            return;
        }

        boolean log = state.is(BlockTags.LOGS);
        if (log && player.getMainHandItem().isCorrectToolForDrops(state)) {
            return;
        }

        if (toast != null) {
            toast.updateProgress(state.is(ModTags.DROPS_STICKS) ? Math.max(percent, 0.0F) : 0.0F);
        } else if (log && percent <= 0.0F) {
            // Same as in vanilla: a player who keeps starting on a log and letting go gets the popup sooner
            resetCount++;
        }
        ci.cancel();
    }

    @Inject(method = "onGetItem", at = @At("HEAD"), cancellable = true)
    private void primitivestart$finishWithStick(ItemStack stack, CallbackInfo ci) {
        if (stack.is(Items.STICK) && SticksTutorial.isActive()) {
            tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
            ci.cancel();
        }
    }
}
