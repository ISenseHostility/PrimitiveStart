package tech.jarno.primitivestart.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import tech.jarno.primitivestart.ModEvents;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.PrimitiveStartConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * A page for recipe viewers about an item that comes from something other than a recipe.
 * <p>
 * The text has no numbers from the config on purpose: viewers build their pages while joining a server, before Balm has
 * synced the server's config, so the client only knows its own values. In singleplayer those are the ones that count,
 * and on a server they decide at most which pages and lines are there.
 */
public record InfoPage(String name, Item item, List<Component> text) {

    /** The pages for every drop that is turned on. */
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

        return pages;
    }

    private static void add(List<InfoPage> pages, Item item, List<String> lines) {
        // Air is what a mistyped item id in the config gives: nothing drops, so there is nothing to explain
        if (item != Items.AIR) {
            pages.add(new InfoPage(lines.get(0), item, lines.stream()
                    .<Component>map(line -> Component.translatable("info." + PrimitiveStart.MOD_ID + "." + line))
                    .toList()));
        }
    }
}
