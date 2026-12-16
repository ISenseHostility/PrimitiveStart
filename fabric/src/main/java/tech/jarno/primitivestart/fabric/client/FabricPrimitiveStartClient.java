package tech.jarno.primitivestart.fabric.client;

import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ClientModInitializer;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.client.PrimitiveStartClient;

public class FabricPrimitiveStartClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(PrimitiveStart.MOD_ID, FabricLoadContext.INSTANCE, new PrimitiveStartClient());
    }
}
