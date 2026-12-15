package tech.jarno.primitivestart.neoforge.client;

import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.client.PrimitiveStartClient;

/** Client-only entry point; NeoForge never loads this class on a dedicated server. */
@Mod(value = PrimitiveStart.MOD_ID, dist = Dist.CLIENT)
public class NeoForgePrimitiveStartClient {

    public NeoForgePrimitiveStartClient(IEventBus modEventBus) {
        BalmClient.initializeMod(PrimitiveStart.MOD_ID, new NeoForgeLoadContext(modEventBus), new PrimitiveStartClient());
    }
}
