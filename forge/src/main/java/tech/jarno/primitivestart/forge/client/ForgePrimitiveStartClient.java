package tech.jarno.primitivestart.forge.client;

import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.client.PrimitiveStartClient;

/** Kept in its own class so the dedicated server never loads client classes. */
public final class ForgePrimitiveStartClient {

    private ForgePrimitiveStartClient() {
    }

    public static void initialize(ForgeLoadContext context) {
        BalmClient.initializeMod(PrimitiveStart.MOD_ID, context, new PrimitiveStartClient());
    }
}
