package tech.jarno.primitivestart.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.primitivestart.entity.PluckableMob;

/**
 * Remembers when a bird was last plucked, also after the world is reloaded, so its feathers take time to grow back. On
 * every mob, because {@code #primitivestart:pluckable} can hold any of them. Only plucked ones save anything.
 */
@Mixin(Mob.class)
public abstract class PluckableMobMixin implements PluckableMob {

    @Unique
    private static final String primitivestart$PLUCKED_AT_KEY = "primitivestart:plucked_at";

    @Unique
    private long primitivestart$pluckedAt = NEVER_PLUCKED;

    @Override
    public long primitivestart$getPluckedAt() {
        return primitivestart$pluckedAt;
    }

    @Override
    public void primitivestart$setPluckedAt(long gameTime) {
        primitivestart$pluckedAt = gameTime;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void primitivestart$readPluckedAt(CompoundTag tag, CallbackInfo ci) {
        primitivestart$pluckedAt = tag.contains(primitivestart$PLUCKED_AT_KEY, Tag.TAG_LONG)
                ? tag.getLong(primitivestart$PLUCKED_AT_KEY)
                : NEVER_PLUCKED;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void primitivestart$savePluckedAt(CompoundTag tag, CallbackInfo ci) {
        if (primitivestart$pluckedAt != NEVER_PLUCKED) {
            tag.putLong(primitivestart$PLUCKED_AT_KEY, primitivestart$pluckedAt);
        }
    }
}
