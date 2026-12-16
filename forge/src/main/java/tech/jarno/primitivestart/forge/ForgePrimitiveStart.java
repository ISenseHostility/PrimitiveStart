package tech.jarno.primitivestart.forge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import tech.jarno.primitivestart.ModEvents;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.forge.client.ForgePrimitiveStartClient;
import tech.jarno.primitivestart.item.ModItems;

@Mod(PrimitiveStart.MOD_ID)
public class ForgePrimitiveStart {

    public ForgePrimitiveStart(FMLJavaModLoadingContext loadingContext) {
        ForgeLoadContext context = new ForgeLoadContext(loadingContext.getModBusGroup());

        Balm.initializeMod(PrimitiveStart.MOD_ID, context, new PrimitiveStart());
        ModItems.registerVanillaTabContents();
        if (FMLEnvironment.dist.isClient()) {
            ForgePrimitiveStartClient.initialize(context);
        }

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
}
