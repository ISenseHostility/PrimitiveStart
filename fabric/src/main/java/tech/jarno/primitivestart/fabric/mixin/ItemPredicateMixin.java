package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.item.BoneShearsItem;

import java.util.Set;

/**
 * Loot tables check {@code match_tool: minecraft:shears} for leaves, cobwebs, grass, vines, etc.
 * Let the mod's shears match those predicates on Fabric (Forge rewrites these loot tables to use tool actions).
 */
@Mixin(ItemPredicate.class)
public abstract class ItemPredicateMixin {

    @WrapOperation(method = "matches", at = @At(value = "INVOKE", target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z"))
    private boolean primitivestart$acceptModShears(Set<?> items, Object item, Operation<Boolean> original) {
        return original.call(items, item) || (item instanceof BoneShearsItem && items.contains(Items.SHEARS));
    }
}
