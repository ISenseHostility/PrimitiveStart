package tech.jarno.primitivestart.item;

import net.blay09.mods.balm.api.item.BalmItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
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

    private ModItems() {
    }

    public static void initialize(BalmItems items) {
        items.registerCreativeModeTab(() -> new ItemStack(bonePickaxe), CREATIVE_TAB);

        register(items, "improvised_planks", id -> improvisedPlanks = new ImprovisedPlanksItem(ModBlocks.improvisedPlanks, new Item.Properties()));

        // Bone (wood level)
        register(items, "bone_sword", id -> boneSword = sword(ModTiers.BONE));
        register(items, "bone_pickaxe", id -> bonePickaxe = pickaxe(ModTiers.BONE));
        register(items, "bone_axe", id -> boneAxe = axe(ModTiers.BONE, 7.0F, -3.2F));
        register(items, "bone_shovel", id -> boneShovel = shovel(ModTiers.BONE));
        register(items, "bone_hoe", id -> boneHoe = hoe(ModTiers.BONE, -1.0F, -2.0F));
        register(items, "bone_shears", id -> boneShears = createShears(ModTiers.BONE));
        register(items, "bone_arrow", id -> boneArrow = new BoneArrowItem(new Item.Properties(), () -> ModEntities.boneArrow.get(), 1.0));

        // Reinforced (raw copper, stone level that can mine iron ore)
        register(items, "reinforced_bone_sword", id -> reinforcedBoneSword = sword(ModTiers.REINFORCED));
        register(items, "reinforced_bone_pickaxe", id -> reinforcedBonePickaxe = pickaxeThatMinesIron(ModTiers.REINFORCED));
        register(items, "reinforced_bone_axe", id -> reinforcedBoneAxe = axe(ModTiers.REINFORCED, 6.0F, -3.1F));
        register(items, "reinforced_bone_shovel", id -> reinforcedBoneShovel = shovel(ModTiers.REINFORCED));
        register(items, "reinforced_bone_hoe", id -> reinforcedBoneHoe = hoe(ModTiers.REINFORCED, -2.0F, -1.0F));
        register(items, "reinforced_bone_shears", id -> reinforcedBoneShears = createShears(ModTiers.REINFORCED));
        register(items, "reinforced_bone_arrow", id -> reinforcedBoneArrow = new BoneArrowItem(new Item.Properties(), () -> ModEntities.reinforcedBoneArrow.get(), 1.5));

        // Plated (gold, iron level)
        register(items, "plated_bone_sword", id -> platedBoneSword = sword(ModTiers.PLATED));
        register(items, "plated_bone_pickaxe", id -> platedBonePickaxe = pickaxeThatMinesIron(ModTiers.PLATED));
        register(items, "plated_bone_axe", id -> platedBoneAxe = axe(ModTiers.PLATED, 6.0F, -3.1F));
        register(items, "plated_bone_shovel", id -> platedBoneShovel = shovel(ModTiers.PLATED));
        register(items, "plated_bone_hoe", id -> platedBoneHoe = hoe(ModTiers.PLATED, -2.0F, -1.0F));
        register(items, "plated_bone_shears", id -> platedBoneShears = createShears(ModTiers.PLATED));
        register(items, "plated_bone_arrow", id -> platedBoneArrow = new BoneArrowItem(new Item.Properties(), () -> ModEntities.platedBoneArrow.get(), 2.0));

        register(items, "reinforcement_upgrade_smithing_template", id -> reinforcementUpgradeSmithingTemplate = createUpgradeTemplate("reinforcement", PrimitiveStart.id("item/empty_slot_raw_copper")));
        register(items, "plating_upgrade_smithing_template", id -> platingUpgradeSmithingTemplate = createUpgradeTemplate("plating", ResourceLocation.withDefaultNamespace("item/empty_slot_ingot")));

        // Also list everything in the matching vanilla tabs
        items.addToCreativeModeTab(ResourceLocation.withDefaultNamespace("tools_and_utilities"), () -> new ItemLike[]{
                bonePickaxe, boneAxe, boneShovel, boneHoe, boneShears,
                reinforcedBonePickaxe, reinforcedBoneAxe, reinforcedBoneShovel, reinforcedBoneHoe, reinforcedBoneShears,
                platedBonePickaxe, platedBoneAxe, platedBoneShovel, platedBoneHoe, platedBoneShears
        });
        items.addToCreativeModeTab(ResourceLocation.withDefaultNamespace("combat"), () -> new ItemLike[]{
                boneSword, reinforcedBoneSword, platedBoneSword,
                boneAxe, reinforcedBoneAxe, platedBoneAxe,
                boneArrow, reinforcedBoneArrow, platedBoneArrow
        });
        items.addToCreativeModeTab(ResourceLocation.withDefaultNamespace("building_blocks"), () -> new ItemLike[]{improvisedPlanks});
        items.addToCreativeModeTab(ResourceLocation.withDefaultNamespace("ingredients"), () -> new ItemLike[]{
                reinforcementUpgradeSmithingTemplate, platingUpgradeSmithingTemplate
        });
    }

    private static void register(BalmItems items, String name, Function<ResourceLocation, Item> factory) {
        items.registerItem(factory, PrimitiveStart.id(name), CREATIVE_TAB);
    }

    // Since 1.20.5 attack damage and speed are item attributes set on the properties.
    // Without attributes(...) a tool deals no more damage than a bare hand.

    private static Item sword(ModTiers tier) {
        return new SwordItem(tier, new Item.Properties().attributes(SwordItem.createAttributes(tier, 3, -2.4F)));
    }

    private static Item pickaxe(ModTiers tier) {
        return new PickaxeItem(tier, new Item.Properties().attributes(PickaxeItem.createAttributes(tier, 1.0F, -2.8F)));
    }

    /** Stone pickaxes can't mine iron ore with this mod; these can, and their tooltip says so. */
    private static Item pickaxeThatMinesIron(ModTiers tier) {
        Component tooltip = Component.translatable("item.primitivestart.tooltip.can_mine_iron_ore").withStyle(ChatFormatting.GRAY);
        return new PickaxeItem(tier, new Item.Properties().attributes(PickaxeItem.createAttributes(tier, 1.0F, -2.8F))) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
                lines.add(tooltip);
            }
        };
    }

    private static Item axe(ModTiers tier, float damage, float speed) {
        return new AxeItem(tier, new Item.Properties().attributes(AxeItem.createAttributes(tier, damage, speed)));
    }

    private static Item shovel(ModTiers tier) {
        return new ShovelItem(tier, new Item.Properties().attributes(ShovelItem.createAttributes(tier, 1.5F, -3.0F)));
    }

    private static Item hoe(ModTiers tier, float damage, float speed) {
        return new HoeItem(tier, new Item.Properties().attributes(HoeItem.createAttributes(tier, damage, speed)));
    }

    /** Shears need the vanilla shears tool component, otherwise they mine leaves, wool and cobwebs at hand speed. */
    private static Item createShears(ModTiers tier) {
        return new BoneShearsItem(tier, new Item.Properties()
                .durability(tier.getUses())
                .component(DataComponents.TOOL, ShearsItem.createToolProperties()));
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
                        ResourceLocation.withDefaultNamespace("item/empty_slot_sword"),
                        ResourceLocation.withDefaultNamespace("item/empty_slot_pickaxe"),
                        ResourceLocation.withDefaultNamespace("item/empty_slot_axe"),
                        ResourceLocation.withDefaultNamespace("item/empty_slot_shovel"),
                        ResourceLocation.withDefaultNamespace("item/empty_slot_hoe"),
                        PrimitiveStart.id("item/empty_slot_shears")
                ),
                List.of(additionSlotIcon)
        );
    }
}
