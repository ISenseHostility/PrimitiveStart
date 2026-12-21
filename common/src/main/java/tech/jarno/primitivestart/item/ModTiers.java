package tech.jarno.primitivestart.item;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import tech.jarno.primitivestart.ModTags;

import java.util.function.Supplier;

/**
 * Tool tiers. Since 1.21 harvest levels are block tags ({@code incorrect_for_*_tool}):
 * <ul>
 *     <li>BONE: like wood, and also can not harvest {@code #primitivestart:needs_copper_tool} (iron ore and raw iron blocks).</li>
 *     <li>REINFORCED (raw copper): like stone, but it can harvest iron ore and raw iron blocks.</li>
 *     <li>PLATED (gold): like iron, with more durability and enchantability, since it needs gold and so comes after iron.</li>
 * </ul>
 * The data pack also adds {@code #primitivestart:needs_copper_tool} to vanilla's wood, stone and gold tags.
 */
public enum ModTiers implements Tier {
    BONE(ModTags.INCORRECT_FOR_BONE_TOOL, 95, 2.0F, 0.0F, 15, () -> Ingredient.of(ModTags.BONES)),
    REINFORCED(ModTags.INCORRECT_FOR_REINFORCED_TOOL, 190, 5.0F, 2.0F, 14, () -> Ingredient.of(ModTags.RAW_COPPERS)),
    PLATED(ModTags.INCORRECT_FOR_PLATED_TOOL, 375, 6.0F, 2.0F, 25, () -> Ingredient.of(ModTags.GOLD_INGOTS));

    private final TagKey<Block> incorrectBlocksForDrops;
    private final int uses;
    private final float speed;
    private final float damage;
    private final int enchantmentValue;
    private final Supplier<Ingredient> repairIngredient;

    ModTiers(TagKey<Block> incorrectBlocksForDrops, int uses, float speed, float damage, int enchantmentValue, Supplier<Ingredient> repairIngredient) {
        this.incorrectBlocksForDrops = incorrectBlocksForDrops;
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
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return incorrectBlocksForDrops;
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairIngredient.get();
    }
}
