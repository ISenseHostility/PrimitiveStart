package tech.jarno.primitivestart;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.block.BalmBlocks;
import net.blay09.mods.balm.api.config.BalmConfig;
import net.blay09.mods.balm.api.entity.BalmEntities;
import net.blay09.mods.balm.api.item.BalmItems;
import net.blay09.mods.balm.api.module.BalmModule;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.entity.ModEntities;
import tech.jarno.primitivestart.item.ModDispenseBehaviors;
import tech.jarno.primitivestart.item.ModItems;

/**
 * Loader independent entry point. Every loader hands this module to Balm, which calls the
 * register* methods at the right time for that loader.
 */
public class PrimitiveStart implements BalmModule {

    public static final String MOD_ID = "primitivestart";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static PrimitiveStartConfig config() {
        return Balm.getConfig().getActiveConfig(PrimitiveStartConfig.class);
    }

    @Override
    public ResourceLocation getId() {
        return id("common");
    }

    @Override
    public void registerConfig(BalmConfig config) {
        config.registerConfig(PrimitiveStartConfig.class);
    }

    @Override
    public void registerBlocks(BalmBlocks blocks) {
        ModBlocks.initialize(blocks);
    }

    @Override
    public void registerItems(BalmItems items) {
        ModItems.initialize(items);
    }

    @Override
    public void registerEntities(BalmEntities entities) {
        ModEntities.initialize(entities);
    }

    @Override
    public void initialize() {
        ModEvents.initialize();
    }

    /**
     * Runs once all registries are filled (Forge: FMLCommonSetupEvent, Fabric: right after Balm init).
     * Balm calls {@link #initialize()} while the mod is still being constructed, when Forge has not
     * registered any items yet, so anything that needs the actual item instances goes here.
     */
    public static void commonSetup() {
        ModDispenseBehaviors.initialize();
    }
}
