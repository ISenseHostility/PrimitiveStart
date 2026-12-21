package tech.jarno.primitivestart.item;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import tech.jarno.primitivestart.ModTags;

import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Tool tiers. Mining levels follow vanilla (0 = wood, 1 = stone, 2 = iron, 3 = diamond):
 * <ul>
 *     <li>BONE: wood level.</li>
 *     <li>REINFORCED (raw copper): stone level, plus it can harvest {@code #primitivestart:needs_copper_tool}
 *     (iron ore and raw iron blocks), which stone, wood, gold and bone tools cannot.</li>
 *     <li>PLATED (gold): iron level, with more durability and enchantability, since it needs gold and so comes after iron.</li>
 * </ul>
 * The needs_copper_tool rule is applied in two places:
 * <ul>
 *     <li>On Forge the tiers are ranked in the TierSortingRegistry, REINFORCED between stone and iron with
 *     {@link #getTag()} naming the blocks it unlocks. Vanilla's tools and every other mod's tools that ask that
 *     registry (Tinkers' Construct, for one) follow the rule from there.</li>
 *     <li>{@code ItemStackMixin} covers the rest: diggers on Fabric, and diggers with tiers nobody ranked on Forge.</li>
 * </ul>
 */
public enum ModTiers implements Tier {
    BONE(0, 95, 2.0F, 0.0F, 15, () -> Ingredient.of(ModTags.BONES)),
    REINFORCED(1, 190, 5.0F, 2.0F, 14, () -> Ingredient.of(ModTags.RAW_COPPERS)),
    PLATED(2, 375, 6.0F, 2.0F, 25, () -> Ingredient.of(ModTags.GOLD_INGOTS));

    private final int level;
    private final int uses;
    private final float speed;
    private final float damage;
    private final int enchantmentValue;
    private final Supplier<Ingredient> repairIngredient;

    ModTiers(int level, int uses, float speed, float damage, int enchantmentValue, Supplier<Ingredient> repairIngredient) {
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.damage = damage;
        this.enchantmentValue = enchantmentValue;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getUses() {
        return uses;
    }

    @Override
    public float getSpeed() {
        return speed;
    }

    @Override
    public float getAttackDamageBonus() {
        return damage;
    }

    @Override
    public int getLevel() {
        return level;
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairIngredient.get();
    }

    /**
     * Forge's {@code Tier#getTag()}: the blocks that need this tier or a better one, once the tier is ranked in the
     * TierSortingRegistry. Forge adds the method to {@link Tier}, hence no {@code @Override}; Fabric never calls it.
     */
    @Nullable
    public TagKey<Block> getTag() {
        return this == REINFORCED ? ModTags.NEEDS_COPPER_TOOL : null;
    }

    /** Tiers the loader already holds to the needs_copper_tool rule itself. Fabric: none. */
    private static Predicate<Tier> rankedByLoader = tier -> false;

    /** Called by the Forge entrypoint: tiers in the TierSortingRegistry are ranked against REINFORCED there. */
    public static void setRankedByLoader(Predicate<Tier> predicate) {
        rankedByLoader = predicate;
    }

    /**
     * Whether {@code ItemStackMixin} keeps this tool away from {@code #primitivestart:needs_copper_tool} blocks:
     * a digger (pickaxe, axe, shovel, hoe, or a mod tool built on them, whose harvest level is its tier's level) below
     * iron level that is not reinforced or plated, and whose tier the loader does not already rank.
     * <p>
     * Any other item keeps its own answer. That includes tools that are tiered items but work out what they can
     * harvest themselves: Tinkers' Construct's tools all carry a level 0 placeholder tier, and their real harvest tier
     * comes from their materials (held to the rule by the TierSortingRegistry on Forge).
     */
    public static boolean isBelowCopperTier(ItemStack stack) {
        if (!(stack.getItem() instanceof DiggerItem digger)) {
            return false;
        }
        Tier tier = digger.getTier();
        return tier != REINFORCED && tier != PLATED && tier.getLevel() < 2 && !rankedByLoader.test(tier);
    }
}
