package tech.jarno.primitivestart.item;

import net.blay09.mods.balm.platform.event.callback.CreativeModeTabCallback;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.ItemLike;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.compat.DispenseCompat;
import tech.jarno.primitivestart.compat.ItemCompat;
import tech.jarno.primitivestart.entity.ModEntities;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class ModItems {

    public static DeferredItem boneSword;
    public static DeferredItem bonePickaxe;
    public static DeferredItem boneAxe;
    public static DeferredItem boneShovel;
    public static DeferredItem boneHoe;
    public static DeferredItem boneShears;
    public static DeferredItem boneArrow;

    public static DeferredItem reinforcedBoneSword;
    public static DeferredItem reinforcedBonePickaxe;
    public static DeferredItem reinforcedBoneAxe;
    public static DeferredItem reinforcedBoneShovel;
    public static DeferredItem reinforcedBoneHoe;
    public static DeferredItem reinforcedBoneShears;
    public static DeferredItem reinforcedBoneArrow;

    public static DeferredItem platedBoneSword;
    public static DeferredItem platedBonePickaxe;
    public static DeferredItem platedBoneAxe;
    public static DeferredItem platedBoneShovel;
    public static DeferredItem platedBoneHoe;
    public static DeferredItem platedBoneShears;
    public static DeferredItem platedBoneArrow;

    public static DeferredItem reinforcementUpgradeSmithingTemplate;
    public static DeferredItem platingUpgradeSmithingTemplate;

    /** Tooltip on the reinforced and plated pickaxes: stone ones can't mine iron ore with this mod, these can. */
    private static final String CAN_MINE_IRON_ORE = "item.primitivestart.tooltip.can_mine_iron_ore";

    private ModItems() {
    }

    public static void initialize(BalmItemRegistrar items) {
        // Bone (wood level)
        boneSword = register(items, "bone_sword", Item::new, p -> p.sword(ModToolMaterials.BONE, 3.0F, -2.4F));
        bonePickaxe = register(items, "bone_pickaxe", Item::new, p -> p.pickaxe(ModToolMaterials.BONE, 1.0F, -2.8F));
        boneAxe = register(items, "bone_axe", ItemCompat.axe(ModToolMaterials.BONE, 7.0F, -3.2F), Function.identity());
        boneShovel = register(items, "bone_shovel", ItemCompat.shovel(ModToolMaterials.BONE, 1.5F, -3.0F), Function.identity());
        boneHoe = register(items, "bone_hoe", ItemCompat.hoe(ModToolMaterials.BONE, -1.0F, -2.0F), Function.identity());
        boneShears = registerShears(items, "bone_shears", ModToolMaterials.BONE);
        boneArrow = register(items, "bone_arrow", p -> new BoneArrowItem(p, () -> ModEntities.boneArrow.value(), 1.0), DispenseCompat::arrow);

        // Reinforced (raw copper, stone level that can mine iron ore)
        reinforcedBoneSword = register(items, "reinforced_bone_sword", Item::new, p -> p.sword(ModToolMaterials.REINFORCED, 3.0F, -2.4F));
        reinforcedBonePickaxe = register(items, "reinforced_bone_pickaxe", p -> new TooltipItem(p, CAN_MINE_IRON_ORE), p -> p.pickaxe(ModToolMaterials.REINFORCED, 1.0F, -2.8F));
        reinforcedBoneAxe = register(items, "reinforced_bone_axe", ItemCompat.axe(ModToolMaterials.REINFORCED, 6.0F, -3.1F), Function.identity());
        reinforcedBoneShovel = register(items, "reinforced_bone_shovel", ItemCompat.shovel(ModToolMaterials.REINFORCED, 1.5F, -3.0F), Function.identity());
        reinforcedBoneHoe = register(items, "reinforced_bone_hoe", ItemCompat.hoe(ModToolMaterials.REINFORCED, -2.0F, -1.0F), Function.identity());
        reinforcedBoneShears = registerShears(items, "reinforced_bone_shears", ModToolMaterials.REINFORCED);
        reinforcedBoneArrow = register(items, "reinforced_bone_arrow", p -> new BoneArrowItem(p, () -> ModEntities.reinforcedBoneArrow.value(), 1.5), DispenseCompat::arrow);

        // Plated (gold, iron level)
        platedBoneSword = register(items, "plated_bone_sword", Item::new, p -> p.sword(ModToolMaterials.PLATED, 3.0F, -2.4F));
        platedBonePickaxe = register(items, "plated_bone_pickaxe", p -> new TooltipItem(p, CAN_MINE_IRON_ORE), p -> p.pickaxe(ModToolMaterials.PLATED, 1.0F, -2.8F));
        platedBoneAxe = register(items, "plated_bone_axe", ItemCompat.axe(ModToolMaterials.PLATED, 6.0F, -3.1F), Function.identity());
        platedBoneShovel = register(items, "plated_bone_shovel", ItemCompat.shovel(ModToolMaterials.PLATED, 1.5F, -3.0F), Function.identity());
        platedBoneHoe = register(items, "plated_bone_hoe", ItemCompat.hoe(ModToolMaterials.PLATED, -2.0F, -1.0F), Function.identity());
        platedBoneShears = registerShears(items, "plated_bone_shears", ModToolMaterials.PLATED);
        platedBoneArrow = register(items, "plated_bone_arrow", p -> new BoneArrowItem(p, () -> ModEntities.platedBoneArrow.value(), 2.0), DispenseCompat::arrow);

        reinforcementUpgradeSmithingTemplate = register(items, "reinforcement_upgrade_smithing_template",
                p -> createUpgradeTemplate("reinforcement", PrimitiveStart.id("container/slot/raw_copper"), p), Function.identity());
        platingUpgradeSmithingTemplate = register(items, "plating_upgrade_smithing_template",
                p -> createUpgradeTemplate("plating", Identifier.withDefaultNamespace("container/slot/ingot"), p), Function.identity());
    }

    public static void initializeCreativeModeTabs(BalmCreativeModeTabRegistrar creativeModeTabs) {
        creativeModeTabs.register(PrimitiveStart.MOD_ID, (id, builder) -> builder
                .title(Component.translatable("itemGroup." + id.getNamespace() + "." + id.getPath()))
                .icon(() -> bonePickaxe.createStack())
                .displayItems((parameters, output) -> {
                    output.accept(ModBlocks.improvisedPlanks);
                    accept(output,
                            boneSword, bonePickaxe, boneAxe, boneShovel, boneHoe, boneShears, boneArrow,
                            reinforcedBoneSword, reinforcedBonePickaxe, reinforcedBoneAxe, reinforcedBoneShovel, reinforcedBoneHoe, reinforcedBoneShears, reinforcedBoneArrow,
                            platedBoneSword, platedBonePickaxe, platedBoneAxe, platedBoneShovel, platedBoneHoe, platedBoneShears, platedBoneArrow,
                            reinforcementUpgradeSmithingTemplate, platingUpgradeSmithingTemplate);
                }));
    }

    private static final Identifier TOOLS_AND_UTILITIES = Identifier.withDefaultNamespace("tools_and_utilities");
    private static final Identifier COMBAT = Identifier.withDefaultNamespace("combat");
    private static final Identifier BUILDING_BLOCKS = Identifier.withDefaultNamespace("building_blocks");
    private static final Identifier INGREDIENTS = Identifier.withDefaultNamespace("ingredients");

    /** Mod items that are also listed in vanilla creative tabs, by tab id. */
    public static Map<Identifier, List<ItemLike>> vanillaTabContents() {
        return Map.of(
                TOOLS_AND_UTILITIES, List.of(
                        bonePickaxe, boneAxe, boneShovel, boneHoe, boneShears,
                        reinforcedBonePickaxe, reinforcedBoneAxe, reinforcedBoneShovel, reinforcedBoneHoe, reinforcedBoneShears,
                        platedBonePickaxe, platedBoneAxe, platedBoneShovel, platedBoneHoe, platedBoneShears),
                COMBAT, List.of(
                        boneSword, reinforcedBoneSword, platedBoneSword,
                        boneAxe, reinforcedBoneAxe, platedBoneAxe,
                        boneArrow, reinforcedBoneArrow, platedBoneArrow),
                BUILDING_BLOCKS, List.of(ModBlocks.improvisedPlanks),
                INGREDIENTS, List.of(reinforcementUpgradeSmithingTemplate, platingUpgradeSmithingTemplate));
    }

    /**
     * Adds the items to the vanilla tabs through Balm. Called by the Fabric and Forge entry points; NeoForge fires its
     * creative tab event on the mod bus, which Balm does not listen to, so it listens to that event itself.
     */
    public static void registerVanillaTabContents() {
        for (Identifier tabId : List.of(TOOLS_AND_UTILITIES, COMBAT, BUILDING_BLOCKS, INGREDIENTS)) {
            CreativeModeTabCallback.BuildContents.forTab(tabId).register((tab, output) -> vanillaTabContents().get(tabId).forEach(output::accept));
        }
    }

    private static void accept(CreativeModeTab.Output output, ItemLike... items) {
        for (ItemLike item : items) {
            output.accept(item);
        }
    }

    private static DeferredItem register(BalmItemRegistrar items, String name, Function<Item.Properties, Item> constructor, Function<Item.Properties, Item.Properties> properties) {
        return items.register(name, constructor, properties).asDeferredItem();
    }

    /**
     * Shears need the vanilla shears tool component, otherwise they mine leaves, wool and cobwebs at hand speed. Unlike
     * vanilla shears they can be repaired with their tier's material, since each tier costs a smithing template.
     */
    private static DeferredItem registerShears(BalmItemRegistrar items, String name, ToolMaterial material) {
        return register(items, name, BoneShearsItem::new, p -> DispenseCompat.shears(p.durability(material.durability()).repairable(material.repairItems())));
    }

    private static SmithingTemplateItem createUpgradeTemplate(String name, Identifier additionSlotIcon, Item.Properties properties) {
        String key = "item." + PrimitiveStart.MOD_ID + "." + name + "_upgrade_smithing_template";
        return new SmithingTemplateItem(
                Component.translatable(key + ".applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable(key + ".ingredients").withStyle(ChatFormatting.BLUE),
                Component.translatable(key + ".base_slot_description"),
                Component.translatable(key + ".additions_slot_description"),
                List.of(
                        Identifier.withDefaultNamespace("container/slot/sword"),
                        Identifier.withDefaultNamespace("container/slot/pickaxe"),
                        Identifier.withDefaultNamespace("container/slot/axe"),
                        Identifier.withDefaultNamespace("container/slot/shovel"),
                        Identifier.withDefaultNamespace("container/slot/hoe"),
                        PrimitiveStart.id("container/slot/shears")
                ),
                List.of(additionSlotIcon),
                properties
        );
    }
}
