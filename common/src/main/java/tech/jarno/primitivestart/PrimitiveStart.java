package tech.jarno.primitivestart;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.config.BalmConfig;
import net.blay09.mods.balm.platform.module.BalmModule;
import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistrar;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.jarno.primitivestart.block.ModBlocks;
import tech.jarno.primitivestart.entity.ModEntities;
import tech.jarno.primitivestart.item.ModItems;

/**
 * Loader independent entry point. Every loader hands this module to Balm, which calls the
 * register* methods at the right time for that loader.
 */
public class PrimitiveStart implements BalmModule {

    public static final String MOD_ID = "primitivestart";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static PrimitiveStartConfig config() {
        return Balm.config().getActiveConfig(PrimitiveStartConfig.class);
    }

    @Override
    public Identifier getId() {
        return id("common");
    }

    @Override
    public void registerConfig(BalmConfig config) {
        config.registerConfig(PrimitiveStartConfig.class);
    }

    @Override
    public void registerBlocks(BalmBlockRegistrar blocks) {
        ModBlocks.initialize(blocks);
    }

    @Override
    public void registerItems(BalmItemRegistrar items) {
        ModItems.initialize(items);
    }

    @Override
    public void registerCreativeModeTabs(BalmCreativeModeTabRegistrar creativeModeTabs) {
        ModItems.initializeCreativeModeTabs(creativeModeTabs);
    }

    @Override
    public void registerEntityTypes(BalmEntityTypeRegistrar entityTypes) {
        ModEntities.initialize(entityTypes);
    }

    @Override
    public void initialize() {
        ModEvents.initialize();
    }
}
