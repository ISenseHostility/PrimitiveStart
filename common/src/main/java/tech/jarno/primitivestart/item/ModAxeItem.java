package tech.jarno.primitivestart.item;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Tier;

/** Exists only because the vanilla constructor is protected. */
public class ModAxeItem extends AxeItem {
    public ModAxeItem(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }
}
