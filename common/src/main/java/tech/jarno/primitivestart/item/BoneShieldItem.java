package tech.jarno.primitivestart.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import tech.jarno.primitivestart.ModTags;

/**
 * Blocks exactly like vanilla's shield, which needs iron, but wears out after about a third of the hits. It has no
 * banner recipe, because vanilla's only takes {@code minecraft:shield}.
 * <p>
 * Forge and NeoForge let any ShieldItem get damaged and disabled by an axe. Vanilla code (and therefore Fabric) only does that
 * for {@code minecraft:shield}; the Fabric module has mixins that make those checks accept this class.
 */
public class BoneShieldItem extends ShieldItem {

    /** Vanilla's shield lasts 336. */
    private static final int DURABILITY = 120;

    public BoneShieldItem(Properties properties) {
        super(properties.durability(DURABILITY));
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(ModTags.BONES);
    }
}
