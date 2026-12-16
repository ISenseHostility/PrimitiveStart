package tech.jarno.primitivestart;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.blay09.mods.balm.platform.event.callback.ServerLifecycleCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import tech.jarno.primitivestart.compat.DispenseCompat;

public final class ModEvents {

    private ModEvents() {
    }

    public static void initialize() {
        BlockCallback.Break.Before.EVENT.register(ModEvents::onBreakBlock);
        // Every item exists by the time a server starts, on every loader
        ServerLifecycleCallback.Starting.EVENT.register(server -> DispenseCompat.registerDispenseBehaviors());
    }

    private static boolean onBreakBlock(LevelAccessor levelAccessor, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, @Nullable Player player) {
        if (!(levelAccessor instanceof Level level) || level.isClientSide() || player == null || player.isCreative()) {
            return true;
        }

        PrimitiveStartConfig config = PrimitiveStart.config();
        if (config.enableStickDrops && state.is(BlockTags.LEAVES)) {
            int chance = config.stickDropChance;
            if (chance > 0 && level.getRandom().nextInt(100) < chance) {
                // popResource honours the doTileDrops game rule
                Block.popResource(level, pos, new ItemStack(Items.STICK));
            }
        }
        return true;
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

        Item boneItem = getItemFromId(config.boneDropItem);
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
     *
     * @return a consuming result when the interaction was handled, otherwise {@link InteractionResult#PASS}
     */
    public static InteractionResult onEntityInteract(Player player, Level level, InteractionHand hand, Entity target) {
        if (player.isSpectator() || !(target instanceof Chicken chicken) || !PrimitiveStart.config().enablePlucking) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);
        if (!isFeatherPlucker(stack) || !chicken.isAlive() || chicken.hurtTime > 0) {
            return InteractionResult.PASS;
        }

        if (level instanceof ServerLevel serverLevel) {
            Item featherItem = getItemFromId(PrimitiveStart.config().featherDropItem);
            if (featherItem != Items.AIR) {
                chicken.spawnAtLocation(serverLevel, new ItemStack(featherItem));
            }
            level.playSound(null, chicken, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
            chicken.hurtServer(serverLevel, chicken.damageSources().generic(), 1.0F);
            stack.hurtAndBreak(1, player, hand);
        }

        return InteractionResult.SUCCESS;
    }

    /** Any shears, plus whatever is in {@code #primitivestart:feather_plucker}. */
    private static boolean isFeatherPlucker(ItemStack stack) {
        return stack.getItem() instanceof ShearsItem || stack.is(ModTags.FEATHER_PLUCKERS);
    }

    public static Item getItemFromId(String itemId) {
        Identifier location = Identifier.tryParse(itemId);
        if (location == null) {
            PrimitiveStart.LOGGER.warn("Invalid item id '{}' in the Primitive Start config", itemId);
            return Items.AIR;
        }
        return BuiltInRegistries.ITEM.getValue(location);
    }
}
