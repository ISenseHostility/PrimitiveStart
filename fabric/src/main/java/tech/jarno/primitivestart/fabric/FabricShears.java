package tech.jarno.primitivestart.fabric;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import tech.jarno.primitivestart.item.BoneShearsItem;

public final class FabricShears {

    private FabricShears() {
    }

    /** True when vanilla asks for {@code minecraft:shears} and the stack holds one of the mod's shears. */
    public static boolean isModShearsFor(ItemStack stack, Item requested) {
        return requested == Items.SHEARS && stack.getItem() instanceof BoneShearsItem;
    }
}
