package tech.jarno.primitivestart;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {

    /** Blocks that only drop for an axe while {@code requireAxeForLogs} is on. Only counts for blocks an axe can mine. */
    public static final TagKey<Block> NEEDS_AXE = TagKey.create(Registries.BLOCK, PrimitiveStart.id("needs_axe"));
    /** Blocks that have a chance to drop a stick while {@code enableStickDrops} is on. */
    public static final TagKey<Block> DROPS_STICKS = TagKey.create(Registries.BLOCK, PrimitiveStart.id("drops_sticks"));

    /** Mobs that have a chance to drop extra bones while {@code enableBoneDrops} is on. */
    public static final TagKey<EntityType<?>> DROPS_EXTRA_BONES = TagKey.create(Registries.ENTITY_TYPE, PrimitiveStart.id("drops_extra_bones"));

    /** Mobs besides chickens that can be plucked while {@code enablePlucking} is on. */
    public static final TagKey<EntityType<?>> PLUCKABLE = TagKey.create(Registries.ENTITY_TYPE, PrimitiveStart.id("pluckable"));

    /** Blocks that need at least a reinforced (copper) tool to drop anything. Empty while {@code requireCopperForIron} is off. */
    public static final TagKey<Block> NEEDS_COPPER_TOOL = TagKey.create(Registries.BLOCK, PrimitiveStart.id("needs_copper_tool"));

    /** Blocks each tier can not harvest (1.21 replaced numeric mining levels with these tags). */
    public static final TagKey<Block> INCORRECT_FOR_BONE_TOOL = TagKey.create(Registries.BLOCK, PrimitiveStart.id("incorrect_for_bone_tool"));
    public static final TagKey<Block> INCORRECT_FOR_REINFORCED_TOOL = TagKey.create(Registries.BLOCK, PrimitiveStart.id("incorrect_for_reinforced_tool"));
    public static final TagKey<Block> INCORRECT_FOR_PLATED_TOOL = TagKey.create(Registries.BLOCK, PrimitiveStart.id("incorrect_for_plated_tool"));

    public static final TagKey<Item> BONES = TagKey.create(Registries.ITEM, PrimitiveStart.id("bones"));
    public static final TagKey<Item> RAW_COPPERS = TagKey.create(Registries.ITEM, PrimitiveStart.id("raw_coppers"));
    public static final TagKey<Item> GOLD_INGOTS = TagKey.create(Registries.ITEM, PrimitiveStart.id("gold_ingots"));
    /** Items besides shears that pluck a feather from a chicken or another bird. */
    public static final TagKey<Item> FEATHER_PLUCKERS = TagKey.create(Registries.ITEM, PrimitiveStart.id("feather_plucker"));
    /**
     * Copper pickaxes of other mods that mine like stone ones. They can harvest {@link #NEEDS_COPPER_TOOL} all the same. By
     * default the one that mods bring over from newer versions, which they all register as {@code minecraft:copper_pickaxe}.
     */
    public static final TagKey<Item> COPPER_PICKAXES = TagKey.create(Registries.ITEM, PrimitiveStart.id("copper_pickaxes"));

    private ModTags() {
    }
}
