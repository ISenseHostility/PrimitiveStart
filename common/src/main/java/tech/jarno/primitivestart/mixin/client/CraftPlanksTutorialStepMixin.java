package tech.jarno.primitivestart.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.tutorial.CraftPlanksTutorialStep;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.client.SticksTutorial;

/** "Craft wooden planks" becomes "Craft improvised planks" for a player without logs, and those complete it too. */
@Mixin(CraftPlanksTutorialStep.class)
public abstract class CraftPlanksTutorialStepMixin {

    @Shadow
    @Final
    private static Component CRAFT_TITLE;

    @Shadow
    @Final
    private Tutorial tutorial;

    @Shadow
    private int timeWaiting;

    @Redirect(method = "tick", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/tutorial/CraftPlanksTutorialStep;CRAFT_TITLE:Lnet/minecraft/network/chat/Component;"))
    private Component primitivestart$improvisedPlanks() {
        LocalPlayer player = tutorial.getMinecraft().player;
        boolean hasLogs = player != null && player.getInventory().contains(ItemTags.LOGS);
        return SticksTutorial.isActive() && !hasLogs ? Component.translatable("tutorial.primitivestart.craft_planks.title") : CRAFT_TITLE;
    }

    /** Like vanilla's own check for planks: skip the step for a player who already has them. */
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void primitivestart$skipWithImprovisedPlanks(CallbackInfo ci) {
        LocalPlayer player = tutorial.getMinecraft().player;
        if (timeWaiting == 0 && player != null && SticksTutorial.isActive()
                && player.getInventory().contains(new ItemStack(ModBlocks.improvisedPlanks))) {
            tutorial.setStep(TutorialSteps.NONE);
            ci.cancel();
        }
    }

    @Inject(method = "onGetItem", at = @At("HEAD"), cancellable = true)
    private void primitivestart$finishWithImprovisedPlanks(ItemStack stack, CallbackInfo ci) {
        if (stack.is(ModBlocks.improvisedPlanks.asItem()) && SticksTutorial.isActive()) {
            tutorial.setStep(TutorialSteps.NONE);
            ci.cancel();
        }
    }
}
