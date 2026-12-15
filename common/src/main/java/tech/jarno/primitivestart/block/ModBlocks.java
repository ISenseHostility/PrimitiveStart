package tech.jarno.primitivestart.block;

import net.blay09.mods.balm.api.block.BalmBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import tech.jarno.primitivestart.PrimitiveStart;

public final class ModBlocks {

    public static Block improvisedPlanks;

    private ModBlocks() {
    }

    public static void initialize(BalmBlocks blocks) {
        blocks.registerBlock(id -> improvisedPlanks = new ImprovisedPlanksBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)),
                PrimitiveStart.id("improvised_planks"));
    }
}
