package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.item.BoneShearsItem;

/**
 * Loot tables check {@code match_tool: minecraft:shears} for leaves, cobwebs, grass, vines, etc.
 * Let the mod's shears match those predicates on Fabric (Forge and NeoForge rewrite these loot tables
 * to check for the shears tool action instead). Since Minecraft 26.2 ItemPredicate lives in {@code advancements.predicates}.
 */
@Mixin(ItemPredicate.class)
public abstract class ItemPredicateMixin {

    @WrapOperation(method = "test(Lnet/minecraft/world/item/ItemInstance;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemInstance;is(Lnet/minecraft/core/HolderSet;)Z"))
    private boolean primitivestart$acceptModShears(ItemInstance stack, HolderSet<Item> items, Operation<Boolean> original) {
        return original.call(stack, items)
                || (stack.typeHolder().value() instanceof BoneShearsItem && items.contains(Items.SHEARS.builtInRegistryHolder()));
    }
}
