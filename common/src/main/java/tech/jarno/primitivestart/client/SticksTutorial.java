package tech.jarno.primitivestart.client;

import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.PrimitiveStartConfig;

/**
 * Vanilla's tutorial popups, which every new installation shows, tell a new player to punch a tree and to make planks
 * from it. With this mod that gets them nothing, so the mixins in {@code mixin.client} let those steps point to leaves,
 * sticks and Improvised Planks instead.
 */
public final class SticksTutorial {

    private SticksTutorial() {
    }

    /** Not while punching trees works, and not when leaves drop no sticks either: then there is nothing better to point to. */
    public static boolean isActive() {
        PrimitiveStartConfig config = PrimitiveStart.config();
        return config.requireAxeForLogs && config.enableStickDrops && config.stickDropChance > 0;
    }
}
