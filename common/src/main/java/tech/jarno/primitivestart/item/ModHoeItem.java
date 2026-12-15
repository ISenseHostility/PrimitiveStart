package tech.jarno.primitivestart.item;

import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Tier;

/** Exists only because the vanilla constructor is protected. */
public class ModHoeItem extends HoeItem {
    public ModHoeItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }
}
