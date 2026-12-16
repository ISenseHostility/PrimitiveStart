package tech.jarno.primitivestart.neoforge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import tech.jarno.primitivestart.ModEvents;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.item.ModItems;

import java.util.List;

@Mod(PrimitiveStart.MOD_ID)
public class NeoForgePrimitiveStart {

    public NeoForgePrimitiveStart(ModContainer modContainer, IEventBus modEventBus) {
        Balm.initializeMod(PrimitiveStart.MOD_ID, new NeoForgeLoadContext(modContainer, modEventBus), new PrimitiveStart());

        // Balm's creative tab callback does not reach NeoForge's creative tab event (it is fired on the mod bus)
        modEventBus.addListener(this::onBuildCreativeModeTabContents);
        NeoForge.EVENT_BUS.addListener(this::onEntityInteract);
    }

    private void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        List<ItemLike> items = ModItems.vanillaTabContents().get(event.getTabKey().identifier());
        if (items != null) {
            items.forEach(event::accept);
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
