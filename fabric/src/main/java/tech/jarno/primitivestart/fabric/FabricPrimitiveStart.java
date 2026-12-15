package tech.jarno.primitivestart.fabric;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.block.ImprovisedPlanksBlock;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.item.ImprovisedPlanksItem;
import tech.jarno.primitivestart.item.ModItems;

public class FabricPrimitiveStart implements ModInitializer {

    @Override
    public void onInitialize() {
        Balm.initializeMod(PrimitiveStart.MOD_ID, EmptyLoadContext.INSTANCE, new PrimitiveStart());

        // Balm registers immediately on Fabric, so the registries are already filled here
        PrimitiveStart.commonSetup();

        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.improvisedPlanks, ImprovisedPlanksBlock.FIRE_SPREAD_SPEED, ImprovisedPlanksBlock.FLAMMABILITY);
        FuelRegistry.INSTANCE.add(ModItems.improvisedPlanks, ImprovisedPlanksItem.BURN_TIME);
        // Chicken plucking is hooked in through PlayerInteractOnMixin
    }
}
