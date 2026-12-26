package tech.jarno.primitivestart.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.block.DispenserBlock;
import tech.jarno.primitivestart.item.ModItems;

/**
 * Minecraft 26.1 - 26.3: dispenser behaviours live in a code registry on {@link DispenserBlock}, and the shears tool
 * component is built without registry access.
 */
public final class DispenseCompat {

    private DispenseCompat() {
    }

    public static Item.Properties arrow(Item.Properties properties) {
        return properties;
    }

    public static Item.Properties shears(Item.Properties properties) {
        return properties.component(DataComponents.TOOL, ShearsItem.createToolProperties());
    }

    /** Nothing to do: dispensers put on anything that has an equipment slot. */
    public static Item.Properties equipment(Item.Properties properties) {
        return properties;
    }

    /** Dispensers shoot bone arrows and shear sheep, pumpkins and beehives with bone shears. */
    public static void registerDispenseBehaviors() {
        DispenserBlock.registerProjectileBehavior(ModItems.boneArrow);
        DispenserBlock.registerProjectileBehavior(ModItems.reinforcedBoneArrow);
        DispenserBlock.registerProjectileBehavior(ModItems.platedBoneArrow);
        DispenserBlock.registerBehavior(ModItems.boneShears, new ShearsDispenseItemBehavior());
        DispenserBlock.registerBehavior(ModItems.reinforcedBoneShears, new ShearsDispenseItemBehavior());
        DispenserBlock.registerBehavior(ModItems.platedBoneShears, new ShearsDispenseItemBehavior());
    }
}
