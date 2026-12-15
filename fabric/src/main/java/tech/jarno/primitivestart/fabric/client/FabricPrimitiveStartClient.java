package tech.jarno.primitivestart.fabric.client;

import net.blay09.mods.balm.api.EmptyLoadContext;
import net.blay09.mods.balm.api.client.BalmClient;
import net.fabricmc.api.ClientModInitializer;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.client.PrimitiveStartClient;

public class FabricPrimitiveStartClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(PrimitiveStart.MOD_ID, EmptyLoadContext.INSTANCE, new PrimitiveStartClient());
    }
}
