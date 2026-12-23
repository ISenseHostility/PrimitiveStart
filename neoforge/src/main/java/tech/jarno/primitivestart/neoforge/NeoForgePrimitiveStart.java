package tech.jarno.primitivestart.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import tech.jarno.primitivestart.ModEvents;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.item.VanillaTabPlacement;

@Mod(PrimitiveStart.MOD_ID)
public class NeoForgePrimitiveStart {

    public NeoForgePrimitiveStart(IEventBus modEventBus) {
        Balm.initializeMod(PrimitiveStart.MOD_ID, new NeoForgeLoadContext(modEventBus), new PrimitiveStart());

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onBuildCreativeModeTabContents);
        NeoForge.EVENT_BUS.addListener(this::onEntityInteract);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        // Dispenser registry is not thread safe; enqueueWork runs on the main thread
        event.enqueueWork(PrimitiveStart::commonSetup);
    }

    private void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        for (VanillaTabPlacement placement : VanillaTabPlacement.all()) {
            if (event.getTabKey().equals(placement.tab())) {
                ItemStack previous = new ItemStack(placement.after());
                for (ItemLike item : placement.items()) {
                    ItemStack stack = new ItemStack(item);
                    insertAfter(event, previous, stack);
                    previous = stack;
                }
            }
        }
    }

    /** NeoForge's own insertAfter throws when the existing item is not in the tab or the new one already is. */
    private static void insertAfter(BuildCreativeModeTabContentsEvent event, ItemStack existing, ItemStack stack) {
        boolean hasExisting = event.getParentEntries().contains(existing) && event.getSearchEntries().contains(existing);
        boolean isNew = !event.getParentEntries().contains(stack) && !event.getSearchEntries().contains(stack);
        if (hasExisting && isNew) {
            event.insertAfter(existing, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        } else {
            event.accept(stack);
        }
    }

    private void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        InteractionResult result = ModEvents.onEntityInteract(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());
        if (result.consumesAction()) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }
}
