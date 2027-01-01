package tech.jarno.primitivestart;

import net.blay09.mods.balm.platform.event.callback.ServerLifecycleCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import tech.jarno.primitivestart.compat.DispenseCompat;
import tech.jarno.primitivestart.entity.PluckableMob;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class ModEvents {

    /**
     * Entity tags a player gets once they have seen a hint. Entity tags are saved with the player and kept on respawn,
     * so each hint shows once per player and world. Remove one with {@code /tag <player> remove} to see it again.
     */
    private static final String LOG_HINT_SEEN_TAG = PrimitiveStart.MOD_ID + ".log_hint_seen";
    private static final String IRON_HINT_SEEN_TAG = PrimitiveStart.MOD_ID + ".iron_hint_seen";
    private static final String COPPER_HINT_SEEN_TAG = PrimitiveStart.MOD_ID + ".copper_hint_seen";

    /** Upper limit for the bone options, so a typo in the config can't flood a world with item entities. */
    private static final int MAX_BONES = 64;

    /** Item ids from the config, resolved once per value so a bad id is reported once and not on every drop. */
    private static final Map<String, Item> CONFIG_ITEMS = new ConcurrentHashMap<>();

    private ModEvents() {
    }

    public static void initialize() {
        // Every item exists by the time a server starts, on every loader
        ServerLifecycleCallback.Starting.EVENT.register(server -> DispenseCompat.registerDispenseBehaviors());
    }

    /**
     * Whether a block only drops for an axe: everything in {@code #primitivestart:needs_axe}. Blocks an axe can't mine
     * are left out, because no tool at all would get a drop from those.
     */
    public static boolean needsAxe(BlockState state) {
        return state.is(ModTags.NEEDS_AXE) && state.is(BlockTags.MINEABLE_WITH_AXE) && PrimitiveStart.config().requireAxeForLogs;
    }

    /**
     * The first time a player starts breaking a log without an axe, or iron or copper ore with a pickaxe that can't mine
     * it, tell them why nothing drops: the biggest risk of these rules is players thinking the mod is broken. Called
     * from {@code ServerPlayerGameModeMixin} when the server hears a player started breaking a block.
     */
    public static void onStartBreakingBlock(ServerPlayer player, BlockPos pos) {
        if (player.getAbilities().instabuild) {
            return;
        }

        PrimitiveStartConfig config = PrimitiveStart.config();
        BlockState state = player.level().getBlockState(pos);
        ItemStack tool = player.getMainHandItem();
        // The message is about logs, so other blocks a modpack makes need an axe don't use it up
        if (config.showLogHint && state.is(BlockTags.LOGS) && needsAxe(state) && !tool.isCorrectToolForDrops(state)) {
            // Only point to leaves when they actually drop sticks
            showHintOnce(player, LOG_HINT_SEEN_TAG, Component.translatable(
                    config.enableStickDrops ? "message.primitivestart.log_hint.sticks" : "message.primitivestart.log_hint"));
        }
        if (config.showIronHint && state.is(ModTags.NEEDS_COPPER_TOOL) && isTooWeakPickaxe(tool, state)) {
            // Only point to copper pickaxes when they can be made
            showHintOnce(player, IRON_HINT_SEEN_TAG, Component.translatable(
                    config.craftableCopperTools ? "message.primitivestart.iron_hint" : "message.primitivestart.iron_hint.reinforced", state.getBlock().getName()));
        }
        // The message names the stone pickaxe, so it stays away when a modpack made copper ore need a better one
        if (config.showCopperHint && state.is(BlockTags.COPPER_ORES) && isTooWeakPickaxe(tool, state)
                && new ItemStack(Items.STONE_PICKAXE).isCorrectToolForDrops(state)) {
            showHintOnce(player, COPPER_HINT_SEEN_TAG, Component.translatable("message.primitivestart.copper_hint", state.getBlock().getName()));
        }
    }

    /**
     * Whether this is a pickaxe, whichever mod it is from, that breaks the block without a drop: it is faster than a hand
     * on ore it can't harvest. With anything else the player gets no ore in vanilla either.
     */
    private static boolean isTooWeakPickaxe(ItemStack tool, BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE) && tool.getDestroySpeed(state) > 1.0F && !tool.isCorrectToolForDrops(state);
    }

    private static void showHintOnce(ServerPlayer player, String seenTag, Component hint) {
        // False when the player already has the tag
        if (player.addTag(seenTag)) {
            player.sendOverlayMessage(hint);
        }
    }

    /**
     * Leaves ({@code #primitivestart:drops_sticks}) a player broke have a chance to drop a stick. Called from
     * {@code BlockMixin} at the start of {@code Block#playerDestroy}, which every loader only calls once the break went
     * through: after its break event (so claim and protection mods can still cancel the break) and after the block was
     * removed. Creative mode never gets there.
     */
    public static void dropStickFromLeaves(Level level, Player player, BlockPos pos, BlockState state) {
        if (level.isClientSide() || player.isCreative() || !state.is(ModTags.DROPS_STICKS)) {
            return;
        }

        PrimitiveStartConfig config = PrimitiveStart.config();
        if (config.enableStickDrops) {
            int chance = config.stickDropChance;
            if (chance > 0 && level.getRandom().nextInt(100) < chance) {
                // popResource honours the doTileDrops game rule
                Block.popResource(level, pos, new ItemStack(Items.STICK));
            }
        }
    }

    /**
     * Animals ({@code #primitivestart:drops_extra_bones}) have a chance to drop extra bones. Called from
     * {@code LivingEntityMixin} right where vanilla drops the mob's own loot, so it only happens when the mob drops loot
     * at all (the {@code doMobLoot} game rule, not a baby).
     *
     * @param killedByPlayer vanilla's own check for "killed by a player", the one that decides whether a mob drops experience
     */
    public static void dropExtraBones(ServerLevel level, LivingEntity entity, DamageSource source, boolean killedByPlayer) {
        PrimitiveStartConfig config = PrimitiveStart.config();
        if (!config.enableBoneDrops || !entity.is(ModTags.DROPS_EXTRA_BONES)
                || config.boneDropsRequirePlayerKill && !killedByPlayer) {
            return;
        }

        Item boneItem = configItem("boneDropItem", config.boneDropItem);
        if (boneItem == Items.AIR) {
            return;
        }

        int maxBones = Math.clamp(config.boneDropCount, 0, MAX_BONES)
                + Math.clamp(config.boneDropLootingBonus, 0, MAX_BONES) * lootingLevel(level, source);
        for (int i = 0; i < maxBones; i++) {
            if (entity.getRandom().nextInt(100) < config.boneDropChance) {
                entity.spawnAtLocation(level, new ItemStack(boneItem));
            }
        }
    }

    /** The killer's Looting level, looked up the same way as in vanilla's loot tables. */
    private static int lootingLevel(ServerLevel level, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity killer)) {
            return 0;
        }
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.LOOTING)
                .map(looting -> EnchantmentHelper.getEnchantmentLevel(looting, killer))
                .orElse(0);
    }

    /**
     * Shears (or anything in {@code #primitivestart:feather_plucker}) on a chicken, or on a mob in
     * {@code #primitivestart:pluckable}, pluck a feather. Called from the
     * Forge/NeoForge entity interact event and from a Fabric mixin on Player#interactOn (the same place Forge fires its
     * event), because Balm has no common event for it.
     * <p>
     * It works like shearing a sheep: it doesn't hurt the bird, baby birds can't be plucked, and the feathers have to
     * grow back before the next pluck.
     *
     * @return a consuming result when the interaction was handled, otherwise {@link InteractionResult#PASS}
     */
    public static InteractionResult onEntityInteract(Player player, Level level, InteractionHand hand, Entity target) {
        if (player.isSpectator() || !(target instanceof Mob bird) || !isPluckable(bird) || !PrimitiveStart.config().enablePlucking) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);
        if (!isFeatherPlucker(stack) || !bird.isAlive() || bird.isBaby()) {
            return InteractionResult.PASS;
        }

        // Shears cut leads first, like on a sheep: the bird's own, and those of animals tied to it
        if (bird.isLeashed() || !Leashable.leashableLeashedTo(bird).isEmpty()) {
            return InteractionResult.PASS;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            // Only the server knows when a bird was plucked, so it decides and swings the hand, like for a sheep
            return InteractionResult.CONSUME;
        }

        long regrowTicks = ticksUntilRegrown(bird, serverLevel);
        if (regrowTicks > 0) {
            // Unlike a sheared sheep, a plucked bird looks the same as any other, so say why nothing happens
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendOverlayMessage(Component.translatable("message.primitivestart.feathers_regrowing", minutesAndSeconds(regrowTicks)));
            }
            return InteractionResult.CONSUME;
        }

        pluck(bird, serverLevel, player, SoundSource.PLAYERS);
        stack.hurtAndBreak(1, player, hand);
        return InteractionResult.SUCCESS_SERVER;
    }

    /**
     * A dispenser with shears plucks the first bird in front of it whose feathers have grown back, by the same rules as a
     * player. Called from {@code ShearsDispenseItemBehaviorMixin} when there was nothing else to shear.
     *
     * @return whether a bird was plucked
     */
    public static boolean pluckFromDispenser(ServerLevel level, BlockPos pos) {
        if (!PrimitiveStart.config().enablePlucking) {
            return false;
        }

        for (Mob bird : level.getEntitiesOfClass(Mob.class, new AABB(pos))) {
            if (isPluckable(bird) && bird.isAlive() && !bird.isBaby() && ticksUntilRegrown(bird, level) == 0) {
                pluck(bird, level, null, SoundSource.BLOCKS);
                return true;
            }
        }
        return false;
    }

    /** @param player the one who plucks the bird, or null for a dispenser */
    private static void pluck(Mob bird, ServerLevel level, @Nullable Player player, SoundSource soundSource) {
        ((PluckableMob) bird).primitivestart$setPluckedAt(level.getGameTime());
        Item featherItem = configItem("featherDropItem", PrimitiveStart.config().featherDropItem);
        if (featherItem != Items.AIR) {
            bird.spawnAtLocation(level, new ItemStack(featherItem));
        }
        level.playSound(null, bird, SoundEvents.SHEEP_SHEAR, soundSource, 1.0F, 1.0F);
        // Like shearing a sheep, so sculk sensors pick it up
        bird.gameEvent(GameEvent.SHEAR, player);
    }

    /** How long a bird's feathers still need to grow back, or 0 when it can be plucked. */
    private static long ticksUntilRegrown(Mob bird, Level level) {
        long pluckedAt = ((PluckableMob) bird).primitivestart$getPluckedAt();
        long sincePlucked = level.getGameTime() - pluckedAt;
        // Below 0 when the bird was copied from a world that has been running for longer
        if (pluckedAt == PluckableMob.NEVER_PLUCKED || sincePlucked < 0) {
            return 0;
        }
        return Math.max(0, PrimitiveStart.config().featherRegrowSeconds * 20L - sincePlucked);
    }

    /** Chickens, also other mods' kinds of them, plus whatever is in {@code #primitivestart:pluckable}. */
    private static boolean isPluckable(Mob bird) {
        return bird instanceof Chicken || bird.is(ModTags.PLUCKABLE);
    }

    /** For example 4:05, rounded up so it never says 0:00. */
    private static String minutesAndSeconds(long ticks) {
        long seconds = (ticks + 19) / 20;
        return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    /** Any shears, plus whatever is in {@code #primitivestart:feather_plucker}. */
    private static boolean isFeatherPlucker(ItemStack stack) {
        return stack.getItem() instanceof ShearsItem || stack.is(ModTags.FEATHER_PLUCKERS);
    }

    /**
     * The item a config option names, or air (nothing drops) when it names no item. Looked up once per value and
     * cached, so a mistyped id is logged once, also when the config is changed while the game runs.
     */
    public static Item configItem(String option, String itemId) {
        return CONFIG_ITEMS.computeIfAbsent(option + "=" + itemId, key -> {
            Identifier location = Identifier.tryParse(itemId);
            Optional<Item> item = location == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(location);
            if (item.isEmpty()) {
                PrimitiveStart.LOGGER.warn("Primitive Start config: {} is '{}', which is not an item, so nothing drops", option, itemId);
                return Items.AIR;
            }
            return item.get();
        });
    }
}
