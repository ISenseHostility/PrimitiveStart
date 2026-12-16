package tech.jarno.primitivestart.forge.mixin;

import net.minecraft.core.Holder;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.forge.compat.LazyRegistryHolder;

/**
 * Balm for Forge 26.3 and 26.4 asks for an entry's holder right after queueing the entry, before Forge has
 * registered it, so registering any block, item, entity type or creative tab through Balm throws during mod
 * construction.
 * Until the entry exists, hand out a holder that looks it up when it is first used.
 */
@Mixin(targets = "net.blay09.mods.balm.forge.core.internal.ForgeBalmRegistrar$ForgeBalmHolderRegistration", remap = false)
public abstract class ForgeBalmHolderRegistrationMixin<T> {

    @Shadow
    @Final
    private RegistryObject<T> registryObject;

    @Inject(method = "asHolder", at = @At("HEAD"), cancellable = true, require = 0)
    private void primitivestart$deferHolder(CallbackInfoReturnable<Holder<T>> cir) {
        // Not getHolder(): before registration it throws for registries Forge doesn't wrap, such as creative tabs
        if (!registryObject.isPresent()) {
            cir.setReturnValue(new LazyRegistryHolder<>(registryObject));
        }
    }
}
