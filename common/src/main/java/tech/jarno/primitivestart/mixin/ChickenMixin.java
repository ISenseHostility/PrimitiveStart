package tech.jarno.primitivestart.mixin;

import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.primitivestart.entity.PluckableChicken;

/** Remembers when a chicken was last plucked, also after the world is reloaded, so its feathers take time to grow back. */
@Mixin(Chicken.class)
public abstract class ChickenMixin implements PluckableChicken {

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
    private void primitivestart$readPluckedAt(ValueInput input, CallbackInfo ci) {
        primitivestart$pluckedAt = input.getLongOr(primitivestart$PLUCKED_AT_KEY, NEVER_PLUCKED);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void primitivestart$savePluckedAt(ValueOutput output, CallbackInfo ci) {
        if (primitivestart$pluckedAt != NEVER_PLUCKED) {
            output.putLong(primitivestart$PLUCKED_AT_KEY, primitivestart$pluckedAt);
        }
    }
}
