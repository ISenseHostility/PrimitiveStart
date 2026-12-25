package tech.jarno.primitivestart.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import tech.jarno.primitivestart.ModEvents;
import tech.jarno.primitivestart.ModTags;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.PrimitiveStartConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * A page for recipe viewers about items that come from something other than a recipe, or that need a certain tool.
 * <p>
 * The text has no numbers from the config on purpose: viewers build their pages while joining a server, before Balm has
 * synced the server's config, so the client only knows its own values. In singleplayer those are the ones that count,
 * and on a server they decide at most which pages and lines are there.
 */
public record InfoPage(String name, List<Item> items, List<Component> text) {

    private static final Set<Block> VANILLA_IRON = Set.of(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.RAW_IRON_BLOCK);

    /** The pages for every drop and rule that is turned on. */
    public static List<InfoPage> all() {
        PrimitiveStartConfig config = PrimitiveStart.config();
        List<InfoPage> pages = new ArrayList<>();

        if (config.enableStickDrops && config.stickDropChance > 0) {
            add(pages, Items.STICK, List.of("sticks"));
        }

        if (config.enableBoneDrops && config.boneDropChance > 0 && (config.boneDropCount > 0 || config.boneDropLootingBonus > 0)) {
            List<String> lines = new ArrayList<>(List.of("bones"));
            if (config.boneDropsRequirePlayerKill) {
                lines.add("bones.player_kill");
            }
            if (config.boneDropLootingBonus > 0) {
                lines.add("bones.looting");
            }
            add(pages, ModEvents.configItem("boneDropItem", config.boneDropItem), lines);
        }

        if (config.enablePlucking) {
            add(pages, ModEvents.configItem("featherDropItem", config.featherDropItem), List.of("feathers"));
        }

        // Asks the block tag and not the config, because the server empties the tag when it turned the rule off
        List<Item> iron = blockItems(hasTags() ? state -> state.is(ModTags.NEEDS_COPPER_TOOL)
                : state -> config.requireCopperForIron && VANILLA_IRON.contains(state.getBlock()));
        if (!iron.isEmpty()) {
            iron.add(0, Items.RAW_IRON);
            pages.add(new InfoPage("iron", iron, text(List.of("iron"))));
        }

        List<Item> logs = blockItems(hasTags() ? state -> state.is(BlockTags.LOGS) && ModEvents.needsAxe(state)
                : state -> config.requireAxeForLogs && isNamedLikeLog(state.getBlock()));
        if (!logs.isEmpty()) {
            pages.add(new InfoPage("logs", logs, text(List.of("logs"))));
        }

        return pages;
    }

    /** The heading in REI: the item's name, or the page's own for one about several items. */
    public Component title() {
        return items.size() == 1 ? new ItemStack(items.get(0)).getHoverName() : Component.translatable("info." + PrimitiveStart.MOD_ID + "." + name + ".title");
    }

    private static void add(List<InfoPage> pages, Item item, List<String> lines) {
        // Air is what a mistyped item id in the config gives: nothing drops, so there is nothing to explain
        if (item != Items.AIR) {
            pages.add(new InfoPage(lines.get(0), List.of(item), text(lines)));
        }
    }

    private static List<Component> text(List<String> lines) {
        return lines.stream().<Component>map(line -> Component.translatable("info." + PrimitiveStart.MOD_ID + "." + line)).toList();
    }

    /**
     * Whether the client knows the tags yet. On Fabric, JEI builds its pages when a server sends the recipes, and the
     * tags only come after those. The pages about blocks then go by what vanilla has, and by the client's own config.
     */
    private static boolean hasTags() {
        return Blocks.STONE.defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE);
    }

    private static boolean isNamedLikeLog(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        return block instanceof RotatedPillarBlock
                && (name.endsWith("_log") || name.endsWith("_wood") || name.endsWith("_stem") || name.endsWith("_hyphae"));
    }

    /** The items of all blocks that pass, in a list that can be added to. */
    private static List<Item> blockItems(Predicate<BlockState> blocks) {
        return BuiltInRegistries.BLOCK.stream()
                .filter(block -> blocks.test(block.defaultBlockState()))
                .map(Block::asItem)
                .filter(item -> item != Items.AIR)
                .distinct()
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
