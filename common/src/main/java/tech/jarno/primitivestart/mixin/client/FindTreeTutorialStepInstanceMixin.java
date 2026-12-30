package tech.jarno.primitivestart.mixin.client;

import net.minecraft.client.tutorial.FindTreeTutorialStepInstance;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tech.jarno.primitivestart.client.SticksTutorial;

/** "Find a tree": says that its leaves drop sticks, not to punch it for wood. Looking at leaves already completes it. */
@Mixin(FindTreeTutorialStepInstance.class)
public abstract class FindTreeTutorialStepInstanceMixin {

    @Shadow
    @Final
    private static Component DESCRIPTION;

    @Redirect(method = "tick", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/tutorial/FindTreeTutorialStepInstance;DESCRIPTION:Lnet/minecraft/network/chat/Component;"))
    private Component primitivestart$pointToLeaves() {
        return SticksTutorial.isActive() ? Component.translatable("tutorial.primitivestart.find_tree.description") : DESCRIPTION;
    }
}
