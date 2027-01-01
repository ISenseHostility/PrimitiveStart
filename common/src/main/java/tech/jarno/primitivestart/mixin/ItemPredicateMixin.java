package tech.jarno.primitivestart.mixin;

import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.item.BoneShearsItem;

import java.util.Set;

/**
 * Loot tables, also those of other mods, check for {@code minecraft:shears} to drop leaves, vines and other plants. The
 * mod's shears match such a check too, as long as they pass the rest of it (count, enchantments, ...).
 */
@Mixin(ItemPredicate.class)
public abstract class ItemPredicateMixin {

    @Shadow
    @Final
    @Nullable
    private TagKey<Item> tag;

    @Shadow
    @Final
    @Nullable
    private Set<Item> items;

    @Shadow
    @Final
    private MinMaxBounds.Ints count;

    @Shadow
    @Final
    private MinMaxBounds.Ints durability;

    @Shadow
    @Final
    private EnchantmentPredicate[] enchantments;

    @Shadow
    @Final
    private EnchantmentPredicate[] storedEnchantments;

    @Shadow
    @Final
    @Nullable
    private Potion potion;

    @Shadow
    @Final
    private NbtPredicate nbt;

    @Inject(method = "matches", at = @At("RETURN"), cancellable = true)
    private void primitivestart$acceptModShears(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && stack.getItem() instanceof BoneShearsItem && items != null && items.contains(Items.SHEARS)) {
            // Everything but the item itself still has to match. Without items this doesn't get here again
            cir.setReturnValue(new ItemPredicate(tag, null, count, durability, enchantments, storedEnchantments, potion, nbt).matches(stack));
        }
    }
}
