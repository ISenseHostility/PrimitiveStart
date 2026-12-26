package tech.jarno.primitivestart.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import tech.jarno.primitivestart.ModEvents;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.forge.client.ForgePrimitiveStartClient;
import tech.jarno.primitivestart.item.VanillaTabPlacement;

@Mod(PrimitiveStart.MOD_ID)
public class ForgePrimitiveStart {

    public ForgePrimitiveStart(FMLJavaModLoadingContext loadingContext) {
        IEventBus modEventBus = loadingContext.getModEventBus();
        ForgeLoadContext context = new ForgeLoadContext(modEventBus);

        Balm.initializeMod(PrimitiveStart.MOD_ID, context, new PrimitiveStart());
        if (FMLEnvironment.dist.isClient()) {
            ForgePrimitiveStartClient.initialize(modEventBus, context);
        }

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(ForgePrimitiveStart::onBuildCreativeModeTabContents);
        MinecraftForge.EVENT_BUS.addListener(this::onEntityInteract);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        // Dispenser registry is not thread safe; enqueueWork runs on the main thread
        event.enqueueWork(PrimitiveStart::commonSetup);
    }

    private void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        InteractionResult result = ModEvents.onEntityInteract(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());
        if (result.consumesAction()) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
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
