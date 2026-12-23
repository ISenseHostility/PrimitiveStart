package tech.jarno.primitivestart.fabric;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.world.level.ItemLike;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.block.ImprovisedPlanksBlock;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.item.VanillaTabPlacement;

public class FabricPrimitiveStart implements ModInitializer {

    @Override
    public void onInitialize() {
        Balm.initializeMod(PrimitiveStart.MOD_ID, FabricLoadContext.INSTANCE, new PrimitiveStart());

        // Balm registers immediately on Fabric, so the registries are already filled here
        for (VanillaTabPlacement placement : VanillaTabPlacement.all()) {
            CreativeModeTabEvents.modifyOutputEvent(placement.tab()).register(output -> output.insertAfter(placement.after(), placement.items().toArray(ItemLike[]::new)));
        }
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.improvisedPlanks.asBlock(), ImprovisedPlanksBlock.FIRE_SPREAD_SPEED, ImprovisedPlanksBlock.FLAMMABILITY);
        FabricFuel.register();
        // Chicken plucking is hooked in through PlayerInteractOnMixin
    }
}
