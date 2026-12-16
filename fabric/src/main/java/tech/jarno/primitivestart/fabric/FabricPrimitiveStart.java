package tech.jarno.primitivestart.fabric;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.block.ImprovisedPlanksBlock;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.item.ModItems;

public class FabricPrimitiveStart implements ModInitializer {

    @Override
    public void onInitialize() {
        Balm.initializeMod(PrimitiveStart.MOD_ID, FabricLoadContext.INSTANCE, new PrimitiveStart());
        ModItems.registerVanillaTabContents();

        // Balm registers immediately on Fabric, so the registries are already filled here
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.improvisedPlanks.asBlock(), ImprovisedPlanksBlock.FIRE_SPREAD_SPEED, ImprovisedPlanksBlock.FLAMMABILITY);
        FabricFuel.register();
        // Chicken plucking is hooked in through PlayerInteractOnMixin
    }
}
