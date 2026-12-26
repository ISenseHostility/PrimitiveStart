package tech.jarno.primitivestart.forge.client;

import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.client.PrimitiveStartClient;
import tech.jarno.primitivestart.item.ModItems;

/** Kept in its own class so the dedicated server never loads client classes. */
public final class ForgePrimitiveStartClient {

    private ForgePrimitiveStartClient() {
    }

    public static void initialize(IEventBus modEventBus, ForgeLoadContext context) {
        BalmClient.initializeMod(PrimitiveStart.MOD_ID, context, new PrimitiveStartClient());
        modEventBus.addListener(ForgePrimitiveStartClient::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        // The property registry is not thread safe; enqueueWork runs on the main thread
        event.enqueueWork(() -> ItemProperties.register(ModItems.boneShield, PrimitiveStartClient.BLOCKING, PrimitiveStartClient::isBlocking));
    }
}
