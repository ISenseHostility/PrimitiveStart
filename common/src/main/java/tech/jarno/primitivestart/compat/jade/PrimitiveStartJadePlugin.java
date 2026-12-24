package tech.jarno.primitivestart.compat.jade;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import snownee.jade.addon.harvest.HarvestToolProvider;
import snownee.jade.addon.harvest.ToolHandler;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.item.ModItems;

import java.util.List;

/**
 * Jade shows the first pickaxe from its own list that can mine a block. That list goes from stone straight to iron, so
 * for iron ore it would name the iron pickaxe. This adds the reinforced one in between. Only Jade loads this class:
 * through the annotation on Forge and NeoForge, and through the {@code jade} entrypoint on Fabric.
 */
@WailaPlugin
public class PrimitiveStartJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        try {
            addReinforcedPickaxe();
        } catch (LinkageError | RuntimeException e) {
            // The list isn't part of Jade's API, so another Jade version may not have it
            PrimitiveStart.LOGGER.warn("Couldn't add the reinforced pickaxe to Jade's tools, so Jade shows an iron one for iron ore", e);
        }
    }

    private static void addReinforcedPickaxe() {
        // Loading HarvestToolProvider fills its map, so Jade's own list is there whichever plugin loads first
        ToolHandler handler = HarvestToolProvider.TOOL_HANDLERS.get(ResourceLocation.fromNamespaceAndPath("jade", "pickaxe"));
        List<ItemStack> tools = handler.getTools();
        int stone = 0;
        while (!tools.get(stone).is(Items.STONE_PICKAXE)) {
            stone++;
        }
        tools.add(stone + 1, new ItemStack(ModItems.reinforcedBonePickaxe));
    }
}
