package tech.jarno.primitivestart.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;

/**
 * Bone, reinforced and plated shears.
 * <p>
 * Forge treats every ShearsItem as shears (tool actions), so sheep, leaves, cobwebs, pumpkins and
 * beehives work there out of the box. Vanilla code (and therefore Fabric) only checks for
 * {@code minecraft:shears}; the Fabric module has mixins that make those checks accept this class.
 * <p>
 * Unlike vanilla shears they can be repaired with their tier's material, since each tier costs a smithing template.
 */
public class BoneShearsItem extends ShearsItem {

    private final ModTiers tier;

    public BoneShearsItem(ModTiers tier, Properties properties) {
        super(properties.durability(tier.getUses()));
        this.tier = tier;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return tier.getRepairIngredient().test(repairCandidate) || super.isValidRepairItem(stack, repairCandidate);
    }
}
