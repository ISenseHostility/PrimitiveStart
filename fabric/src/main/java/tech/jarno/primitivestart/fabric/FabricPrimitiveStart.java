package tech.jarno.primitivestart.fabric;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.level.ItemLike;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.block.ImprovisedPlanksBlock;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.item.ImprovisedPlanksItem;
import tech.jarno.primitivestart.item.ModItems;
import tech.jarno.primitivestart.item.VanillaTabPlacement;

public class FabricPrimitiveStart implements ModInitializer {

    @Override
    public void onInitialize() {
        Balm.initializeMod(PrimitiveStart.MOD_ID, EmptyLoadContext.INSTANCE, new PrimitiveStart());

        // Balm registers immediately on Fabric, so the registries are already filled here
        PrimitiveStart.commonSetup();
        for (VanillaTabPlacement placement : VanillaTabPlacement.all()) {
            ItemGroupEvents.modifyEntriesEvent(placement.tab()).register(entries -> entries.addAfter(placement.after(), placement.items().toArray(ItemLike[]::new)));
        }

        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.improvisedPlanks, ImprovisedPlanksBlock.FIRE_SPREAD_SPEED, ImprovisedPlanksBlock.FLAMMABILITY);
        FuelRegistry.INSTANCE.add(ModItems.improvisedPlanks, ImprovisedPlanksItem.BURN_TIME);
        // Chicken plucking is hooked in through PlayerInteractOnMixin
    }
}
