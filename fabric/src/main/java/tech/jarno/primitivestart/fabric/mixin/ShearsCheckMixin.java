package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.fabric.FabricShears;

/**
 * Vanilla only lets {@code minecraft:shears} shear sheep, mooshrooms, snow golems and bogged, and remove wolf armor.
 * (Forge and NeoForge do this through tool actions, so this is Fabric only.)
 */
@Mixin({Sheep.class, MushroomCow.class, SnowGolem.class, Bogged.class, Wolf.class})
public abstract class ShearsCheckMixin {

    @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean primitivestart$acceptModShears(ItemStack stack, Item item, Operation<Boolean> original) {
        return original.call(stack, item) || FabricShears.isModShearsFor(stack, item);
    }
}
