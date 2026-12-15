package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.item.BoneShearsItem;

/**
 * Loot tables check {@code match_tool: minecraft:shears} for leaves, cobwebs, grass, vines, etc.
 * Let the mod's shears match those predicates on Fabric (Forge and NeoForge rewrite these loot tables
 * to check for the shears tool action instead).
 */
@Mixin(ItemPredicate.class)
public abstract class ItemPredicateMixin {

    @WrapOperation(method = "test(Lnet/minecraft/world/item/ItemStack;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/core/HolderSet;)Z"))
    private boolean primitivestart$acceptModShears(ItemStack stack, HolderSet<Item> items, Operation<Boolean> original) {
        return original.call(stack, items)
                || (stack.getItem() instanceof BoneShearsItem && items.contains(BuiltInRegistries.ITEM.wrapAsHolder(Items.SHEARS)));
    }
}
