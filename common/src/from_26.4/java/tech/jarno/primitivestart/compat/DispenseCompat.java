package tech.jarno.primitivestart.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShearsItem;

/**
 * Minecraft 26.4 and later: dispenser behaviours are an item component, and the shears tool component needs registry
 * access, so it is created once the registries are loaded.
 */
public final class DispenseCompat {

    private DispenseCompat() {
    }

    public static Item.Properties arrow(Item.Properties properties) {
        return properties.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE);
    }

    public static Item.Properties shears(Item.Properties properties) {
        return properties
                .delayedComponent(DataComponents.TOOL, ShearsItem::createToolProperties)
                .dispensed(DispenseBehaviorIds.SHEARS);
    }

    public static Item.Properties equipment(Item.Properties properties) {
        return properties.dispensed(DispenseBehaviorIds.EQUIPMENT);
    }

    /** Nothing to do: {@link #arrow}, {@link #shears} and {@link #equipment} already gave the items their dispenser behaviour. */
    public static void registerDispenseBehaviors() {
    }
}
