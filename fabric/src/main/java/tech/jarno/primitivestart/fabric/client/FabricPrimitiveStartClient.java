package tech.jarno.primitivestart.fabric.client;

import net.blay09.mods.balm.api.EmptyLoadContext;
import net.blay09.mods.balm.api.client.BalmClient;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.item.ItemProperties;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.client.PrimitiveStartClient;
import tech.jarno.primitivestart.item.ModItems;

public class FabricPrimitiveStartClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(PrimitiveStart.MOD_ID, EmptyLoadContext.INSTANCE, new PrimitiveStartClient());
        ItemProperties.register(ModItems.boneShield, PrimitiveStartClient.BLOCKING, PrimitiveStartClient::isBlocking);
    }
}
