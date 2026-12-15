package tech.jarno.primitivestart.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import tech.jarno.primitivestart.ModEvents;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.forge.client.ForgePrimitiveStartClient;

@Mod(PrimitiveStart.MOD_ID)
public class ForgePrimitiveStart {

    // No-arg constructor on purpose: Forge only learned to pass FMLJavaModLoadingContext to the
    // constructor in 47.4, and NeoForge for 1.20.1 (47.1.x) never did. That makes get() the only
    // call that works on every 1.20.1 loader, even though newer Forge marks it deprecated.
    @SuppressWarnings("removal")
    public ForgePrimitiveStart() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeLoadContext context = new ForgeLoadContext(modEventBus);

        Balm.initializeMod(PrimitiveStart.MOD_ID, context, new PrimitiveStart());
        if (FMLEnvironment.dist.isClient()) {
            ForgePrimitiveStartClient.initialize(context);
        }

        modEventBus.addListener(this::onCommonSetup);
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
}
