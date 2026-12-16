package tech.jarno.primitivestart.item;

import net.minecraft.world.item.ShearsItem;

/**
 * Bone, reinforced and plated shears.
 * <p>
 * Forge and NeoForge treat every ShearsItem as shears (tool actions / item abilities), so sheep, leaves, cobwebs,
 * pumpkins and beehives work there out of the box. Vanilla code (and therefore Fabric) only checks for
 * {@code minecraft:shears}; the Fabric module has mixins that make those checks accept this class.
 */
public class BoneShearsItem extends ShearsItem {
    public BoneShearsItem(Properties properties) {
        super(properties);
    }
}
