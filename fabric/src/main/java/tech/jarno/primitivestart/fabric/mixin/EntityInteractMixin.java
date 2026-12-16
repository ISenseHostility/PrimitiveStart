package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.fabric.FabricShears;

/** Cutting leads and shearing off equipment (wolf armor, saddles, ...) with the mod's shears on Fabric. */
@Mixin({Entity.class, LeashFenceKnotEntity.class})
public abstract class EntityInteractMixin {

    @WrapOperation(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private boolean primitivestart$acceptModShears(ItemStack stack, Object item, Operation<Boolean> original) {
        return original.call(stack, item) || FabricShears.isModShearsFor(stack, item);
    }
}
