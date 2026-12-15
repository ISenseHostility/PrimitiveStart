package tech.jarno.primitivestart;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {

    /** Blocks that need at least a reinforced (copper) tool to drop anything. */
    public static final TagKey<Block> NEEDS_COPPER_TOOL = TagKey.create(Registries.BLOCK, PrimitiveStart.id("needs_copper_tool"));

    /** Blocks each tier can not harvest (1.21 replaced numeric mining levels with these tags). */
    public static final TagKey<Block> INCORRECT_FOR_BONE_TOOL = TagKey.create(Registries.BLOCK, PrimitiveStart.id("incorrect_for_bone_tool"));
    public static final TagKey<Block> INCORRECT_FOR_REINFORCED_TOOL = TagKey.create(Registries.BLOCK, PrimitiveStart.id("incorrect_for_reinforced_tool"));
    public static final TagKey<Block> INCORRECT_FOR_PLATED_TOOL = TagKey.create(Registries.BLOCK, PrimitiveStart.id("incorrect_for_plated_tool"));

    public static final TagKey<Item> BONES = TagKey.create(Registries.ITEM, PrimitiveStart.id("bones"));
    public static final TagKey<Item> RAW_COPPERS = TagKey.create(Registries.ITEM, PrimitiveStart.id("raw_coppers"));
    public static final TagKey<Item> GOLD_INGOTS = TagKey.create(Registries.ITEM, PrimitiveStart.id("gold_ingots"));
    /** Items besides shears that pluck a feather from a chicken. */
    public static final TagKey<Item> FEATHER_PLUCKERS = TagKey.create(Registries.ITEM, PrimitiveStart.id("feather_plucker"));

    private ModTags() {
    }
}
