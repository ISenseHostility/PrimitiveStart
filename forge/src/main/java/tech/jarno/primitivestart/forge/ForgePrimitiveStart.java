package tech.jarno.primitivestart.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.TierSortingRegistry;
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
import tech.jarno.primitivestart.item.ModTiers;
import tech.jarno.primitivestart.item.VanillaTabPlacement;

import java.util.List;

@Mod(PrimitiveStart.MOD_ID)
public class ForgePrimitiveStart {

    // No-arg constructor on purpose: Forge only learned to pass FMLJavaModLoadingContext to the
    // constructor in 47.4, and NeoForge for 1.20.1 (47.1.x) never did. That makes get() the only
    // call that works on every 1.20.1 loader, even though newer Forge marks it deprecated.
    @SuppressWarnings("removal")
    public ForgePrimitiveStart() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeLoadContext context = new ForgeLoadContext(modEventBus);

        registerTiers();
        Balm.initializeMod(PrimitiveStart.MOD_ID, context, new PrimitiveStart());
        if (FMLEnvironment.dist.isClient()) {
            ForgePrimitiveStartClient.initialize(modEventBus, context);
        }

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(ForgePrimitiveStart::onBuildCreativeModeTabContents);
        MinecraftForge.EVENT_BUS.addListener(this::onEntityInteract);
    }

    /**
     * Ranks the tool tiers in Forge's TierSortingRegistry, which vanilla's tools and other mods' tools (Tinkers'
     * Construct, for one) ask whether a tool can harvest a block: bone next to wood, reinforced between stone and
     * iron holding {@code #primitivestart:needs_copper_tool}, plated next to iron. "copper" and "plated" are the
     * names 2.0.0 used. Needs to happen while the mod is constructed, before Forge sorts the tiers.
     */
    private static void registerTiers() {
        TierSortingRegistry.registerTier(ModTiers.BONE, PrimitiveStart.id("bone"), List.of(Tiers.WOOD), List.of(Tiers.STONE));
        TierSortingRegistry.registerTier(ModTiers.REINFORCED, PrimitiveStart.id("copper"), List.of(Tiers.STONE), List.of(Tiers.IRON));
        TierSortingRegistry.registerTier(ModTiers.PLATED, PrimitiveStart.id("plated"), List.of(Tiers.IRON), List.of(Tiers.DIAMOND));
        ModTiers.setRankedByLoader(TierSortingRegistry::isTierSorted);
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
