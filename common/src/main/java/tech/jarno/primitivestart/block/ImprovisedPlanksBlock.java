package tech.jarno.primitivestart.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Crude planks made from sticks. Burns like regular planks.
 * <p>
 * The two methods below override the Forge/NeoForge block extension defaults (they are not part of vanilla, hence no
 * {@code @Override}). On Fabric the same values are registered through FlammableBlockRegistry.
 */
public class ImprovisedPlanksBlock extends Block {

    public static final int FLAMMABILITY = 20;
    public static final int FIRE_SPREAD_SPEED = 5;

    public ImprovisedPlanksBlock(Properties properties) {
        super(properties);
    }

    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return FLAMMABILITY;
    }

    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return FIRE_SPREAD_SPEED;
    }
}
