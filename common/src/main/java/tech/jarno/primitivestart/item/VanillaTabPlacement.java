package tech.jarno.primitivestart.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import tech.jarno.primitivestart.block.ModBlocks;

import java.util.List;

/**
 * Mod items that are also listed in a vanilla creative tab, right after the vanilla item they compare to: each tier
 * follows the vanilla tier it mines like. Every loader has its own event for this, because Balm can only add items to
 * the end of a tab. When a modpack took the vanilla item out of the tab, the items go to the end after all.
 */
public record VanillaTabPlacement(ResourceKey<CreativeModeTab> tab, ItemLike after, List<ItemLike> items) {

    private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS = vanillaTab("building_blocks");
    private static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES = vanillaTab("tools_and_utilities");
    private static final ResourceKey<CreativeModeTab> COMBAT = vanillaTab("combat");
    private static final ResourceKey<CreativeModeTab> INGREDIENTS = vanillaTab("ingredients");

    /** Only call this once the items are registered. */
    public static List<VanillaTabPlacement> all() {
        return List.of(
                place(BUILDING_BLOCKS, Items.OAK_PLANKS, ModBlocks.improvisedPlanks),

                // Same order as vanilla's own tool sets
                place(TOOLS_AND_UTILITIES, Items.WOODEN_HOE,
                        ModItems.boneShovel, ModItems.bonePickaxe, ModItems.boneAxe, ModItems.boneHoe),
                place(TOOLS_AND_UTILITIES, Items.STONE_HOE,
                        ModItems.reinforcedBoneShovel, ModItems.reinforcedBonePickaxe, ModItems.reinforcedBoneAxe, ModItems.reinforcedBoneHoe),
                place(TOOLS_AND_UTILITIES, Items.IRON_HOE,
                        ModItems.platedBoneShovel, ModItems.platedBonePickaxe, ModItems.platedBoneAxe, ModItems.platedBoneHoe),
                place(TOOLS_AND_UTILITIES, Items.SHEARS,
                        ModItems.boneShears, ModItems.reinforcedBoneShears, ModItems.platedBoneShears),

                place(COMBAT, Items.WOODEN_SWORD, ModItems.boneSword),
                place(COMBAT, Items.STONE_SWORD, ModItems.reinforcedBoneSword),
                place(COMBAT, Items.IRON_SWORD, ModItems.platedBoneSword),
                place(COMBAT, Items.WOODEN_AXE, ModItems.boneAxe),
                place(COMBAT, Items.STONE_AXE, ModItems.reinforcedBoneAxe),
                place(COMBAT, Items.IRON_AXE, ModItems.platedBoneAxe),
                place(COMBAT, Items.WOODEN_SPEAR, ModItems.boneSpear),
                place(COMBAT, Items.STONE_SPEAR, ModItems.reinforcedBoneSpear),
                place(COMBAT, Items.IRON_SPEAR, ModItems.platedBoneSpear),
                place(COMBAT, Items.SHIELD, ModItems.boneShield),
                place(COMBAT, Items.ARROW, ModItems.boneArrow, ModItems.reinforcedBoneArrow, ModItems.platedBoneArrow),

                place(INGREDIENTS, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE,
                        ModItems.reinforcementUpgradeSmithingTemplate, ModItems.platingUpgradeSmithingTemplate));
    }

    private static VanillaTabPlacement place(ResourceKey<CreativeModeTab> tab, ItemLike after, ItemLike... items) {
        return new VanillaTabPlacement(tab, after, List.of(items));
    }

    private static ResourceKey<CreativeModeTab> vanillaTab(String name) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(name));
    }
}
