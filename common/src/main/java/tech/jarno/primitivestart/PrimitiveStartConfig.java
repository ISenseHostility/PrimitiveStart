package tech.jarno.primitivestart;

import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;
import net.blay09.mods.balm.platform.config.reflection.Synced;

@Config(PrimitiveStart.MOD_ID)
public class PrimitiveStartConfig {

    // Synced because the client predicts mining speed from it.
    @Synced
    @Comment("Logs (#minecraft:logs) can only be harvested with an axe. Without one they break slowly and drop nothing.")
    public boolean requireAxeForLogs = true;

    @Comment("The first time a player hits a log without an axe, tell them on the action bar that logs need one.")
    public boolean showLogHint = true;

    // Synced so the client swings the hand only when the server will actually pluck.
    @Synced
    @Comment("Use shears on a chicken to pluck a feather from it.")
    public boolean enablePlucking = true;

    @Comment("Item ID dropped when plucking a chicken (e.g. 'minecraft:feather').")
    public String featherDropItem = "minecraft:feather";

    @Comment("Animals have a chance to drop extra bones when they die.")
    public boolean enableBoneDrops = true;

    @Comment("Item ID dropped as the extra bone (e.g. 'minecraft:bone').")
    public String boneDropItem = "minecraft:bone";

    @Comment("Breaking leaves has a chance to drop a stick.")
    public boolean enableStickDrops = true;

    @Comment("Chance (0-100) for leaves to drop a stick.")
    public int stickDropChance = 15;
}
