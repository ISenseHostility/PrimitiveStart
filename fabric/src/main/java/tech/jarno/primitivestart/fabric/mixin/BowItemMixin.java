package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.item.BoneArrowItem;

/**
 * Vanilla only treats {@code minecraft:arrow} as infinite with an Infinity bow ({@code infinite && ammo.is(Items.ARROW)}).
 * Let bone arrows pass that check too, so they aren't used up and can't be picked up again, like vanilla arrows.
 * Forge and NeoForge call {@code ArrowItem#isInfinite} instead, which {@link BoneArrowItem} overrides.
 */
@Mixin(BowItem.class)
public abstract class BowItemMixin {

    @WrapOperation(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean primitivestart$infiniteBoneArrows(ItemStack ammo, Item item, Operation<Boolean> original) {
        return original.call(ammo, item) || (item == Items.ARROW && ammo.getItem() instanceof BoneArrowItem);
    }
}
