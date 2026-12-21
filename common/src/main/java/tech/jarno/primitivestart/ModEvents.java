package tech.jarno.primitivestart;

import net.blay09.mods.balm.platform.event.callback.ServerLifecycleCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import tech.jarno.primitivestart.compat.DispenseCompat;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class ModEvents {

    /** Damage a pluck does to the chicken. A chicken with this much health or less left is not plucked. */
    private static final float PLUCK_DAMAGE = 1.0F;

    /**
     * Entity tag a player gets once they have seen the log hint. Entity tags are saved with the player and kept on
     * respawn, so the hint shows once per player and world. Remove it with {@code /tag <player> remove} to see it again.
     */
    private static final String LOG_HINT_SEEN_TAG = PrimitiveStart.MOD_ID + ".log_hint_seen";

    /** Item ids from the config, resolved once per value so a bad id is reported once and not on every drop. */
    private static final Map<String, Item> CONFIG_ITEMS = new ConcurrentHashMap<>();

    private ModEvents() {
    }

    public static void initialize() {
        // Every item exists by the time a server starts, on every loader
        ServerLifecycleCallback.Starting.EVENT.register(server -> DispenseCompat.registerDispenseBehaviors());
    }

    /**
     * The first time a player starts breaking a log without an axe, tell them why it takes so long and drops nothing:
     * the biggest risk of the axe rule is players thinking the mod is broken. Called from
     * {@code ServerPlayerGameModeMixin} when the server hears a player started breaking a block.
     */
    public static void onStartBreakingBlock(ServerPlayer player, BlockPos pos) {
        PrimitiveStartConfig config = PrimitiveStart.config();
        if (!config.requireAxeForLogs || !config.showLogHint || player.getAbilities().instabuild
                || player.entityTags().contains(LOG_HINT_SEEN_TAG)) {
            return;
        }

        BlockState state = player.level().getBlockState(pos);
        if (!state.is(BlockTags.LOGS) || player.getMainHandItem().isCorrectToolForDrops(state)) {
            return;
        }

        player.addTag(LOG_HINT_SEEN_TAG);
        // Only point to leaves when they actually drop sticks
        String key = config.enableStickDrops ? "message.primitivestart.log_hint.sticks" : "message.primitivestart.log_hint";
        player.sendOverlayMessage(Component.translatable(key));
    }

    /**
     * Leaves a player broke have a chance to drop a stick. Called from {@code BlockMixin} at the start of
     * {@code Block#playerDestroy}, which every loader only calls once the break went through: after its break event
     * (so claim and protection mods can still cancel the break) and after the block was removed. Creative mode never
     * gets there.
     */
    public static void dropStickFromLeaves(Level level, Player player, BlockPos pos, BlockState state) {
        if (level.isClientSide() || player.isCreative() || !state.is(BlockTags.LEAVES)) {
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
     * Animals have a chance to drop extra bones. Called from {@code LivingEntityMixin} right where vanilla drops the
     * mob's own loot, so it only happens when the mob drops loot at all (the {@code doMobLoot} game rule, not a baby).
     */
    public static void dropExtraBones(ServerLevel level, Entity entity) {
        if (!(entity instanceof Animal animal)) {
            return;
        }

        PrimitiveStartConfig config = PrimitiveStart.config();
        if (!config.enableBoneDrops) {
            return;
        }

        Item boneItem = configItem("boneDropItem", config.boneDropItem);
        if (boneItem == Items.AIR) {
            return;
        }

        // Two 50% rolls: 0-2 extra bones per animal
        for (int i = 0; i < 2; i++) {
            if (animal.getRandom().nextBoolean()) {
                animal.spawnAtLocation(level, new ItemStack(boneItem));
            }
        }
    }

    /**
     * Shears (or anything in {@code #primitivestart:feather_plucker}) on a chicken pluck a feather. Called from the
     * Forge/NeoForge entity interact event and from a Fabric mixin on Player#interactOn (the same place Forge fires its
     * event), because Balm has no common event for it.
     * <p>
     * Each pluck costs the chicken half a heart, and no feather comes off when that hit doesn't land. Plucking never
     * kills: baby chickens and chickens down to their last half heart are left alone.
     *
     * @return a consuming result when the interaction was handled, otherwise {@link InteractionResult#PASS}
     */
    public static InteractionResult onEntityInteract(Player player, Level level, InteractionHand hand, Entity target) {
        if (player.isSpectator() || !(target instanceof Chicken chicken) || !PrimitiveStart.config().enablePlucking) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);
        // Health and age are synced to the client, so it predicts the same outcome as the server
        if (!isFeatherPlucker(stack) || !chicken.isAlive() || chicken.isBaby() || chicken.hurtTime > 0
                || chicken.getHealth() <= PLUCK_DAMAGE) {
            return InteractionResult.PASS;
        }

        if (level instanceof ServerLevel serverLevel) {
            // The half heart is the price of the feather: when the hit doesn't land (the chicken is invulnerable,
            // still recovering from the last hit, or another mod protects it) nothing is plucked
            if (!chicken.hurtServer(serverLevel, chicken.damageSources().generic(), PLUCK_DAMAGE)) {
                return InteractionResult.PASS;
            }
            Item featherItem = configItem("featherDropItem", PrimitiveStart.config().featherDropItem);
            if (featherItem != Items.AIR) {
                chicken.spawnAtLocation(serverLevel, new ItemStack(featherItem));
            }
            level.playSound(null, chicken, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
            // Like shearing a sheep, so sculk sensors pick it up
            chicken.gameEvent(GameEvent.SHEAR, player);
            stack.hurtAndBreak(1, player, hand);
        }

        return InteractionResult.SUCCESS;
    }

    /** Any shears, plus whatever is in {@code #primitivestart:feather_plucker}. */
    private static boolean isFeatherPlucker(ItemStack stack) {
        return stack.getItem() instanceof ShearsItem || stack.is(ModTags.FEATHER_PLUCKERS);
    }

    /**
     * The item a config option names, or air (nothing drops) when it names no item. Looked up once per value and
     * cached, so a mistyped id is logged once, also when the config is changed while the game runs.
     */
    private static Item configItem(String option, String itemId) {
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
