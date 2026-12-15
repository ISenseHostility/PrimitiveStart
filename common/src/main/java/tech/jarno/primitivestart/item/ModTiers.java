package tech.jarno.primitivestart.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import tech.jarno.primitivestart.ModTags;

import java.util.function.Supplier;

/**
 * Tool tiers. Mining levels follow vanilla (0 = wood, 1 = stone, 2 = iron, 3 = diamond):
 * <ul>
 *     <li>BONE: wood level.</li>
 *     <li>REINFORCED (raw copper): stone level, plus it can harvest {@code #primitivestart:needs_copper_tool}
 *     (iron ore), which stone, wood, gold and bone tools cannot.</li>
 *     <li>PLATED (gold): iron level.</li>
 * </ul>
 * The needs_copper_tool rule is applied by {@code ItemStackMixin} so it works the same on every loader.
 */
public enum ModTiers implements Tier {
    BONE(0, 95, 2.0F, 0.0F, 15, () -> Ingredient.of(ModTags.BONES)),
    REINFORCED(1, 190, 5.0F, 2.0F, 14, () -> Ingredient.of(ModTags.RAW_COPPERS)),
    PLATED(2, 200, 6.0F, 2.0F, 25, () -> Ingredient.of(ModTags.GOLD_INGOTS));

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
     * Whether the tool is good enough for {@code #primitivestart:needs_copper_tool} blocks:
     * a reinforced or plated tool, or any tool of iron level or above (iron, diamond, netherite, modded).
     */
    public static boolean isCopperTierOrBetter(ItemStack stack) {
        if (stack.getItem() instanceof TieredItem tieredItem) {
            Tier tier = tieredItem.getTier();
            return tier == REINFORCED || tier == PLATED || tier.getLevel() >= 2;
        }
        return false;
    }
}
