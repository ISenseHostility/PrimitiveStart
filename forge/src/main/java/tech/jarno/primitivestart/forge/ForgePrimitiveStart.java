package tech.jarno.primitivestart.forge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import tech.jarno.primitivestart.ModEvents;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.forge.client.ForgePrimitiveStartClient;
import tech.jarno.primitivestart.item.VanillaTabPlacement;

@Mod(PrimitiveStart.MOD_ID)
public class ForgePrimitiveStart {

    public ForgePrimitiveStart(FMLJavaModLoadingContext loadingContext) {
        ForgeLoadContext context = new ForgeLoadContext(loadingContext.getModBusGroup());

        Balm.initializeMod(PrimitiveStart.MOD_ID, context, new PrimitiveStart());
        if (FMLEnvironment.dist.isClient()) {
            ForgePrimitiveStartClient.initialize(context);
        }

        BuildCreativeModeTabContentsEvent.BUS.addListener(ForgePrimitiveStart::onBuildCreativeModeTabContents);

        // Returning true cancels the event, so the player does nothing else with the item
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener((PlayerInteractEvent.EntityInteractSpecific event) -> {
            InteractionResult result = ModEvents.onEntityInteract(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());
            if (result.consumesAction()) {
                event.setCancellationResult(result);
                return true;
            }
            return false;
        });
    }

    private static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        for (VanillaTabPlacement placement : VanillaTabPlacement.all()) {
            if (event.getTabKey().equals(placement.tab())) {
                ItemStack previous = new ItemStack(placement.after());
                for (ItemLike item : placement.items()) {
                    ItemStack stack = new ItemStack(item);
                    // Adds the item to the end when the previous one isn't in the tab
                    event.getEntries().putAfter(previous, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                    previous = stack;
                }
            }
        }
    }
}
