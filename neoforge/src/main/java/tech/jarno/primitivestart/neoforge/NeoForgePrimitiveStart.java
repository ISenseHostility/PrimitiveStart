package tech.jarno.primitivestart.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import tech.jarno.primitivestart.ModEvents;
import tech.jarno.primitivestart.PrimitiveStart;

@Mod(PrimitiveStart.MOD_ID)
public class NeoForgePrimitiveStart {

    public NeoForgePrimitiveStart(IEventBus modEventBus) {
        Balm.initializeMod(PrimitiveStart.MOD_ID, new NeoForgeLoadContext(modEventBus), new PrimitiveStart());

        modEventBus.addListener(this::onCommonSetup);
        NeoForge.EVENT_BUS.addListener(this::onEntityInteract);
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
