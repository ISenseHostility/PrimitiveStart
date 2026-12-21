package tech.jarno.primitivestart.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.Tier;

/**
 * Bone, reinforced and plated shears.
 * <p>
 * Forge treats every ShearsItem as shears (tool actions), so sheep, leaves, cobwebs, pumpkins and
 * beehives work there out of the box. Vanilla code (and therefore Fabric) only checks for
 * {@code minecraft:shears}; the Fabric module has mixins that make those checks accept this class.
 */
public class BoneShearsItem extends ShearsItem {

    private final Tier tier;

    public BoneShearsItem(Tier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    /** Unlike vanilla shears, these can be repaired with their tier's material, since each tier costs a template. */
    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return tier.getRepairIngredient().test(repairCandidate) || super.isValidRepairItem(stack, repairCandidate);
    }
}
