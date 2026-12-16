package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.fabric.FabricShears;

/** Shearing the block off a sulfur cube with the mod's shears on Fabric. The sulfur cube was added in 26.2. */
@Mixin(SulfurCube.class)
public abstract class SulfurCubeMixin {

    @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private boolean primitivestart$acceptModShears(ItemStack stack, Object item, Operation<Boolean> original) {
        return original.call(stack, item) || FabricShears.isModShearsFor(stack, item);
    }
}
