package tech.jarno.primitivestart.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.primitivestart.ModEvents;

/**
 * Extra bones from animals. Hooked in right after the mob dropped its loot table, which vanilla only does when mob loot
 * is enabled ({@code doMobLoot}) and the mob is not a baby. On Forge and NeoForge these drops still go through the
 * living drops event like every other death drop.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /** Above 0 for five seconds after a player (or their tamed wolf) hurt the mob: vanilla's "killed by a player". */
    @Shadow
    protected int lastHurtByPlayerMemoryTime;

    @Inject(method = "dropAllDeathLoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;dropCustomDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V"))
    private void primitivestart$dropExtraBones(ServerLevel level, DamageSource source, CallbackInfo ci) {
        ModEvents.dropExtraBones(level, (LivingEntity) (Object) this, source, lastHurtByPlayerMemoryTime > 0);
    }
}
