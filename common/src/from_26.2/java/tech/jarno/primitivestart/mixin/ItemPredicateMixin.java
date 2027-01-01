package tech.jarno.primitivestart.mixin;

import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.item.BoneShearsItem;

import java.util.Optional;

/**
 * Loot tables, also those of other mods, check for {@code minecraft:shears} to drop leaves, vines and other plants. The
 * mod's shears match such a check too, as long as they pass the rest of it (count, enchantments, ...). Since
 * Minecraft 26.2 ItemPredicate lives in {@code advancements.predicates}.
 */
@Mixin(ItemPredicate.class)
public abstract class ItemPredicateMixin {

    @Inject(method = "test(Lnet/minecraft/world/item/ItemInstance;)Z", at = @At("RETURN"), cancellable = true)
    private void primitivestart$acceptModShears(ItemInstance stack, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !(stack.typeHolder().value() instanceof BoneShearsItem)) {
            return;
        }

        ItemPredicate predicate = (ItemPredicate) (Object) this;
        if (predicate.items().isPresent() && predicate.items().get().contains(BuiltInRegistries.ITEM.wrapAsHolder(Items.SHEARS))) {
            // Everything but the item itself still has to match. Without items this doesn't get here again
            cir.setReturnValue(new ItemPredicate(Optional.empty(), predicate.count(), predicate.components()).test(stack));
        }
    }
}
