package tech.jarno.primitivestart.item;

import net.minecraft.world.item.ToolMaterial;
import tech.jarno.primitivestart.ModTags;

/**
 * Tool materials. Harvest levels are block tags ({@code incorrect_for_*_tool}):
 * <ul>
 *     <li>BONE: like wood, and also can not harvest {@code #primitivestart:needs_copper_tool} (iron ore and raw iron blocks).</li>
 *     <li>REINFORCED (raw copper): like stone, but it can harvest iron ore and raw iron blocks.</li>
 *     <li>PLATED (gold): like iron, with more durability and enchantability, since it needs gold and so comes after iron.</li>
 * </ul>
 * The data pack also adds {@code #primitivestart:needs_copper_tool} to vanilla's wood, stone and gold tags.
 */
public final class ModToolMaterials {

    public static final ToolMaterial BONE = new ToolMaterial(ModTags.INCORRECT_FOR_BONE_TOOL, 95, 2.0F, 0.0F, 15, ModTags.BONES);
    public static final ToolMaterial REINFORCED = new ToolMaterial(ModTags.INCORRECT_FOR_REINFORCED_TOOL, 190, 5.0F, 2.0F, 14, ModTags.RAW_COPPERS);
    public static final ToolMaterial PLATED = new ToolMaterial(ModTags.INCORRECT_FOR_PLATED_TOOL, 375, 6.0F, 2.0F, 25, ModTags.GOLD_INGOTS);

    private ModToolMaterials() {
    }
}
