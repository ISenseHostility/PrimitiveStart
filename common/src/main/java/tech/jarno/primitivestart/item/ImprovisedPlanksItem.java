package tech.jarno.primitivestart.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * Furnace fuel like regular planks. {@link #getBurnTime} overrides the Forge/NeoForge item extension default
 * (not vanilla, hence no {@code @Override}); Fabric registers the value through FuelRegistry.
 */
public class ImprovisedPlanksItem extends BlockItem {

    public static final int BURN_TIME = 300;

    public ImprovisedPlanksItem(Block block, Properties properties) {
        super(block, properties);
    }

    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return BURN_TIME;
    }
}
