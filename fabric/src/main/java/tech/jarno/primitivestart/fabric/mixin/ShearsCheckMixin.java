package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.fabric.FabricShears;

/**
 * Vanilla only lets {@code minecraft:shears} shear sheep, mooshrooms, snow golems, bogged and copper golems.
 * (Forge and NeoForge do this through tool actions, so this is Fabric only.)
 */
@Mixin({Sheep.class, MushroomCow.class, SnowGolem.class, Bogged.class, CopperGolem.class})
public abstract class ShearsCheckMixin {

    @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private boolean primitivestart$acceptModShears(ItemStack stack, Object item, Operation<Boolean> original) {
        return original.call(stack, item) || FabricShears.isModShearsFor(stack, item);
    }
}
