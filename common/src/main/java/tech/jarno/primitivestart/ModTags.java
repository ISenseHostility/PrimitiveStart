package tech.jarno.primitivestart;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {

    /** Blocks that need at least a reinforced (copper) tool to drop anything. */
    public static final TagKey<Block> NEEDS_COPPER_TOOL = TagKey.create(Registries.BLOCK, PrimitiveStart.id("needs_copper_tool"));

    public static final TagKey<Item> BONES = TagKey.create(Registries.ITEM, PrimitiveStart.id("bones"));
    public static final TagKey<Item> RAW_COPPERS = TagKey.create(Registries.ITEM, PrimitiveStart.id("raw_coppers"));
    public static final TagKey<Item> GOLD_INGOTS = TagKey.create(Registries.ITEM, PrimitiveStart.id("gold_ingots"));
    /** Items besides shears that pluck a feather from a chicken. */
    public static final TagKey<Item> FEATHER_PLUCKERS = TagKey.create(Registries.ITEM, PrimitiveStart.id("feather_plucker"));

    private ModTags() {
    }
}
