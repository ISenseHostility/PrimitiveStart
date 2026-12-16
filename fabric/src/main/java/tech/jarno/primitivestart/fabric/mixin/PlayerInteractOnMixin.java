package tech.jarno.primitivestart.fabric.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.ModEvents;

/**
 * Chicken plucking on Fabric. Forge and NeoForge fire their entity interact events from {@link Player#interactOn}, so
 * hooking the same method here makes every loader behave the same. Fabric API's UseEntityCallback is not used because
 * it is only fired from the network packet handler, which fake players (Carpet bots, Create deployers, ...) skip.
 */
@Mixin(Player.class)
public abstract class PlayerInteractOnMixin {

    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void primitivestart$pluckChicken(Entity entity, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        Player player = (Player) (Object) this;
        InteractionResult result = ModEvents.onEntityInteract(player, player.level(), hand, entity);
        if (result.consumesAction()) {
            cir.setReturnValue(result);
        }
    }
}
