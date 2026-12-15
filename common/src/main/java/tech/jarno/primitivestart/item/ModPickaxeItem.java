package tech.jarno.primitivestart.item;

import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;

/** Exists only because the vanilla constructor is protected. */
public class ModPickaxeItem extends PickaxeItem {
    public ModPickaxeItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }
}
