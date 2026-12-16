package tech.jarno.primitivestart.block;

import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import tech.jarno.primitivestart.compat.ItemCompat;
import tech.jarno.primitivestart.item.ImprovisedPlanksItem;

public final class ModBlocks {

    public static DeferredBlock improvisedPlanks;

    private ModBlocks() {
    }

    public static void initialize(BalmBlockRegistrar blocks) {
        improvisedPlanks = blocks.register("improvised_planks", ImprovisedPlanksBlock::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS))
                .withItem(ImprovisedPlanksItem::new, ItemCompat::woodBlockFuel)
                .asDeferredBlock();
    }
}
