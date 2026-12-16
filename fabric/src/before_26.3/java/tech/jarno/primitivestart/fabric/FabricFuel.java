package tech.jarno.primitivestart.fabric;

import net.fabricmc.fabric.api.registry.FuelValueEvents;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.item.ImprovisedPlanksItem;

/** Minecraft 26.1 and 26.2: furnace fuels are registered through Fabric API. */
public final class FabricFuel {

    private FabricFuel() {
    }

    public static void register() {
        FuelValueEvents.BUILD.register((builder, context) -> builder.add(ModBlocks.improvisedPlanks, ImprovisedPlanksItem.BURN_TIME));
    }
}
