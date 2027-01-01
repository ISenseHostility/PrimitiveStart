package tech.jarno.primitivestart;

import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;
import net.blay09.mods.balm.platform.config.reflection.Synced;

@Config(PrimitiveStart.MOD_ID)
public class PrimitiveStartConfig {

    // Synced because the client predicts mining speed from it.
    @Synced
    @Comment("Logs (the block tag #primitivestart:needs_axe) can only be harvested with an axe. Without one they break slowly and drop nothing.")
    public boolean requireAxeForLogs = true;

    @Comment("The first time a player hits a log without an axe, tell them on the action bar that logs need one.")
    public boolean showLogHint = true;

    // Not synced: the server empties the block tag when this is off, and clients get their tags from the server.
    @Comment("Iron ore (the block tag #primitivestart:needs_copper_tool) can only be harvested with a reinforced bone tool, a copper tool or better. Turn this off to let stone tools mine it again. A change counts after a restart of the game or server.")
    public boolean requireCopperForIron = true;

    // Not synced: only the server crafts.
    @Comment("Minecraft's own copper tools can be crafted. Turn this off if you want to need reinforced bone tools: copper tools you find still work. A change counts after a restart of the game or server.")
    public boolean craftableCopperTools = true;

    @Comment("The first time a player hits iron ore with a pickaxe that can't mine it, tell them on the action bar which ones can.")
    public boolean showIronHint = true;

    @Comment("The first time a player hits copper ore with a pickaxe that can't mine it, tell them on the action bar that it needs a stone one.")
    public boolean showCopperHint = true;

    // Synced so the client only leaves the interaction to the server when plucking is on.
    @Synced
    @Comment("Use shears on a chicken, or another bird in the entity type tag #primitivestart:pluckable, to pluck a feather from it. Dispensers with shears do it, too.")
    public boolean enablePlucking = true;

    @Comment("Item ID dropped when plucking a bird (e.g. 'minecraft:feather').")
    public String featherDropItem = "minecraft:feather";

    @Comment("How many seconds a plucked bird's feathers take to grow back. Until then it can't be plucked again.")
    public int featherRegrowSeconds = 300;

    @Comment("Animals (the entity type tag #primitivestart:drops_extra_bones) have a chance to drop extra bones when they die.")
    public boolean enableBoneDrops = true;

    @Comment("Item ID dropped as the extra bone (e.g. 'minecraft:bone').")
    public String boneDropItem = "minecraft:bone";

    @Comment("How many extra bones an animal can drop (0-64).")
    public int boneDropCount = 2;

    @Comment("Chance (0-100) for each of those bones to drop.")
    public int boneDropChance = 50;

    @Comment("How many more extra bones each level of Looting can add, at the same chance (0-64). 0 turns the bonus off.")
    public int boneDropLootingBonus = 1;

    @Comment("Only drop extra bones when a player killed the animal, so mob farms don't flood bones.")
    public boolean boneDropsRequirePlayerKill = false;

    @Comment("Breaking leaves (the block tag #primitivestart:drops_sticks) has a chance to drop a stick.")
    public boolean enableStickDrops = true;

    @Comment("Chance (0-100) for leaves to drop a stick.")
    public int stickDropChance = 15;

    @Comment("The bonus chest of a new world holds bones, sticks and food (the loot table primitivestart:chests/bonus_chest) instead of an axe, a pickaxe and wood.")
    public boolean primitiveBonusChest = true;
}
