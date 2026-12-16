package tech.jarno.primitivestart.compat;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.function.Function;

/**
 * Minecraft 26.3 and later: axes, shovels and hoes are plain items whose behaviour comes from their properties, and
 * furnace fuel is an item component.
 */
public final class ItemCompat {

    private ItemCompat() {
    }

    public static Function<Item.Properties, Item> axe(ToolMaterial material, float attackDamage, float attackSpeed) {
        return properties -> new Item(properties.axe(material, attackDamage, attackSpeed));
    }

    public static Function<Item.Properties, Item> shovel(ToolMaterial material, float attackDamage, float attackSpeed) {
        return properties -> new Item(properties.shovel(material, attackDamage, attackSpeed));
    }

    public static Function<Item.Properties, Item> hoe(ToolMaterial material, float attackDamage, float attackSpeed) {
        return properties -> new Item(properties.hoe(material, attackDamage, attackSpeed));
    }

    /** Burns as long as vanilla planks. */
    public static Item.Properties woodBlockFuel(Item.Properties properties) {
        return properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
    }
}
