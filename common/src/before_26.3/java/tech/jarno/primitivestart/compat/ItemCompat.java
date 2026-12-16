package tech.jarno.primitivestart.compat;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;

import java.util.function.Function;

/**
 * Minecraft 26.1 and 26.2: axes, shovels and hoes are their own item classes (stripping logs, making paths, tilling),
 * and furnace fuels are registered per loader (Fabric's FuelValueEvents, NeoForge's {@code furnace_fuels} data map,
 * Forge's IForgeItem#getBurnTime).
 */
public final class ItemCompat {

    private ItemCompat() {
    }

    public static Function<Item.Properties, Item> axe(ToolMaterial material, float attackDamage, float attackSpeed) {
        return properties -> new AxeItem(material, attackDamage, attackSpeed, properties);
    }

    public static Function<Item.Properties, Item> shovel(ToolMaterial material, float attackDamage, float attackSpeed) {
        return properties -> new ShovelItem(material, attackDamage, attackSpeed, properties);
    }

    public static Function<Item.Properties, Item> hoe(ToolMaterial material, float attackDamage, float attackSpeed) {
        return properties -> new HoeItem(material, attackDamage, attackSpeed, properties);
    }

    public static Item.Properties woodBlockFuel(Item.Properties properties) {
        return properties;
    }
}
