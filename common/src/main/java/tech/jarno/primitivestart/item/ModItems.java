package tech.jarno.primitivestart.item;

import net.blay09.mods.balm.api.item.BalmItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.ItemLike;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.entity.ModEntities;

import java.util.List;
import java.util.function.Function;

public final class ModItems {

    public static final ResourceLocation CREATIVE_TAB = PrimitiveStart.id(PrimitiveStart.MOD_ID);

    public static Item improvisedPlanks;

    public static Item boneSword;
    public static Item bonePickaxe;
    public static Item boneAxe;
    public static Item boneShovel;
    public static Item boneHoe;
    public static Item boneShears;
    public static Item boneArrow;

    public static Item reinforcedBoneSword;
    public static Item reinforcedBonePickaxe;
    public static Item reinforcedBoneAxe;
    public static Item reinforcedBoneShovel;
    public static Item reinforcedBoneHoe;
    public static Item reinforcedBoneShears;
    public static Item reinforcedBoneArrow;

    public static Item platedBoneSword;
    public static Item platedBonePickaxe;
    public static Item platedBoneAxe;
    public static Item platedBoneShovel;
    public static Item platedBoneHoe;
    public static Item platedBoneShears;
    public static Item platedBoneArrow;

    public static Item reinforcementUpgradeSmithingTemplate;
    public static Item platingUpgradeSmithingTemplate;

    /** Tooltip on the reinforced and plated pickaxes: stone ones can't mine iron ore with this mod, these can. */
    private static final String CAN_MINE_IRON_ORE = "item.primitivestart.tooltip.can_mine_iron_ore";

    private ModItems() {
    }

    public static void initialize(BalmItems items) {
        items.registerCreativeModeTab(CREATIVE_TAB, () -> new ItemStack(bonePickaxe));

        register(items, "improvised_planks", id -> improvisedPlanks = new ImprovisedPlanksItem(ModBlocks.improvisedPlanks, new Item.Properties()));

        // Bone (wood level)
        register(items, "bone_sword", id -> boneSword = new SwordItem(ModTiers.BONE, 3, -2.4F, new Item.Properties()));
        register(items, "bone_pickaxe", id -> bonePickaxe = new ModPickaxeItem(ModTiers.BONE, 1, -2.8F, new Item.Properties()));
        register(items, "bone_axe", id -> boneAxe = new ModAxeItem(ModTiers.BONE, 7.0F, -3.2F, new Item.Properties()));
        register(items, "bone_shovel", id -> boneShovel = new ShovelItem(ModTiers.BONE, 1.5F, -3.0F, new Item.Properties()));
        register(items, "bone_hoe", id -> boneHoe = new ModHoeItem(ModTiers.BONE, -1, -2.0F, new Item.Properties()));
        register(items, "bone_shears", id -> boneShears = new BoneShearsItem(ModTiers.BONE, new Item.Properties()));
        register(items, "bone_arrow", id -> boneArrow = new BoneArrowItem(new Item.Properties(), () -> ModEntities.boneArrow.get(), 1.0));

        // Reinforced (raw copper)
        register(items, "reinforced_bone_sword", id -> reinforcedBoneSword = new SwordItem(ModTiers.REINFORCED, 3, -2.4F, new Item.Properties()));
        register(items, "reinforced_bone_pickaxe", id -> reinforcedBonePickaxe = new ModPickaxeItem(ModTiers.REINFORCED, 1, -2.8F, new Item.Properties(), CAN_MINE_IRON_ORE));
        register(items, "reinforced_bone_axe", id -> reinforcedBoneAxe = new ModAxeItem(ModTiers.REINFORCED, 6.0F, -3.1F, new Item.Properties()));
        register(items, "reinforced_bone_shovel", id -> reinforcedBoneShovel = new ShovelItem(ModTiers.REINFORCED, 1.5F, -3.0F, new Item.Properties()));
        register(items, "reinforced_bone_hoe", id -> reinforcedBoneHoe = new ModHoeItem(ModTiers.REINFORCED, -2, -1.0F, new Item.Properties()));
        register(items, "reinforced_bone_shears", id -> reinforcedBoneShears = new BoneShearsItem(ModTiers.REINFORCED, new Item.Properties()));
        register(items, "reinforced_bone_arrow", id -> reinforcedBoneArrow = new BoneArrowItem(new Item.Properties(), () -> ModEntities.reinforcedBoneArrow.get(), 1.5));

        // Plated (gold)
        register(items, "plated_bone_sword", id -> platedBoneSword = new SwordItem(ModTiers.PLATED, 3, -2.4F, new Item.Properties()));
        register(items, "plated_bone_pickaxe", id -> platedBonePickaxe = new ModPickaxeItem(ModTiers.PLATED, 1, -2.8F, new Item.Properties(), CAN_MINE_IRON_ORE));
        register(items, "plated_bone_axe", id -> platedBoneAxe = new ModAxeItem(ModTiers.PLATED, 6.0F, -3.1F, new Item.Properties()));
        register(items, "plated_bone_shovel", id -> platedBoneShovel = new ShovelItem(ModTiers.PLATED, 1.5F, -3.0F, new Item.Properties()));
        register(items, "plated_bone_hoe", id -> platedBoneHoe = new ModHoeItem(ModTiers.PLATED, -2, -1.0F, new Item.Properties()));
        register(items, "plated_bone_shears", id -> platedBoneShears = new BoneShearsItem(ModTiers.PLATED, new Item.Properties()));
        register(items, "plated_bone_arrow", id -> platedBoneArrow = new BoneArrowItem(new Item.Properties(), () -> ModEntities.platedBoneArrow.get(), 2.0));

        register(items, "reinforcement_upgrade_smithing_template", id -> reinforcementUpgradeSmithingTemplate = createUpgradeTemplate("reinforcement", PrimitiveStart.id("item/empty_slot_raw_copper")));
        register(items, "plating_upgrade_smithing_template", id -> platingUpgradeSmithingTemplate = createUpgradeTemplate("plating", new ResourceLocation("item/empty_slot_ingot")));

        // Also list everything in the matching vanilla tabs
        items.addToCreativeModeTab(new ResourceLocation("tools_and_utilities"), () -> new ItemLike[]{
                bonePickaxe, boneAxe, boneShovel, boneHoe, boneShears,
                reinforcedBonePickaxe, reinforcedBoneAxe, reinforcedBoneShovel, reinforcedBoneHoe, reinforcedBoneShears,
                platedBonePickaxe, platedBoneAxe, platedBoneShovel, platedBoneHoe, platedBoneShears
        });
        items.addToCreativeModeTab(new ResourceLocation("combat"), () -> new ItemLike[]{
                boneSword, reinforcedBoneSword, platedBoneSword,
                boneAxe, reinforcedBoneAxe, platedBoneAxe,
                boneArrow, reinforcedBoneArrow, platedBoneArrow
        });
        items.addToCreativeModeTab(new ResourceLocation("building_blocks"), () -> new ItemLike[]{improvisedPlanks});
        items.addToCreativeModeTab(new ResourceLocation("ingredients"), () -> new ItemLike[]{
                reinforcementUpgradeSmithingTemplate, platingUpgradeSmithingTemplate
        });
    }

    private static void register(BalmItems items, String name, Function<ResourceLocation, Item> factory) {
        items.registerItem(factory, PrimitiveStart.id(name), CREATIVE_TAB);
    }

    private static SmithingTemplateItem createUpgradeTemplate(String name, ResourceLocation additionSlotIcon) {
        String key = "item." + PrimitiveStart.MOD_ID + "." + name + "_upgrade_smithing_template";
        return new SmithingTemplateItem(
                Component.translatable(key + ".applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable(key + ".ingredients").withStyle(ChatFormatting.BLUE),
                Component.translatable("upgrade." + PrimitiveStart.MOD_ID + "." + name + "_upgrade").withStyle(ChatFormatting.GRAY),
                Component.translatable(key + ".base_slot_description"),
                Component.translatable(key + ".additions_slot_description"),
                List.of(
                        new ResourceLocation("item/empty_slot_sword"),
                        new ResourceLocation("item/empty_slot_pickaxe"),
                        new ResourceLocation("item/empty_slot_axe"),
                        new ResourceLocation("item/empty_slot_shovel"),
                        new ResourceLocation("item/empty_slot_hoe"),
                        PrimitiveStart.id("item/empty_slot_shears")
                ),
                List.of(additionSlotIcon)
        );
    }
}
