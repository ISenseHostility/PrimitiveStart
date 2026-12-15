package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.fabric.FabricShears;

/** Carving pumpkins and harvesting honeycomb with the mod's shears on Fabric. */
@Mixin({PumpkinBlock.class, BeehiveBlock.class})
public abstract class ShearsBlockCheckMixin {

    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean primitivestart$acceptModShears(ItemStack stack, Item item, Operation<Boolean> original) {
        return original.call(stack, item) || FabricShears.isModShearsFor(stack, item);
    }
}
