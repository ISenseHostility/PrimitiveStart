package tech.jarno.primitivestart;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.BreakBlockEvent;
import net.blay09.mods.balm.api.event.LivingDeathEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class ModEvents {

    private ModEvents() {
    }

    public static void initialize() {
        Balm.getEvents().onEvent(BreakBlockEvent.class, ModEvents::onBreakBlock);
        Balm.getEvents().onEvent(LivingDeathEvent.class, ModEvents::onLivingDeath);
    }

    private static void onBreakBlock(BreakBlockEvent event) {
        Level level = event.getLevel();
        Player player = event.getPlayer();
        if (level.isClientSide() || player == null || player.isCreative()) {
            return;
        }

        PrimitiveStartConfig config = PrimitiveStart.config();
        BlockState state = event.getState();
        if (config.enableStickDrops && state.is(BlockTags.LEAVES)) {
            int chance = config.stickDropChance;
            if (chance > 0 && level.getRandom().nextInt(100) < chance) {
                // popResource honours the doTileDrops game rule
                Block.popResource(level, event.getPos(), new ItemStack(Items.STICK));
            }
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide() || !(entity instanceof Animal animal)) {
            return;
        }

        PrimitiveStartConfig config = PrimitiveStart.config();
        if (!config.enableBoneDrops || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            return;
        }

        Item boneItem = getItemFromId(config.boneDropItem);
        if (boneItem == Items.AIR) {
            return;
        }

        // Two 50% rolls: 0-2 extra bones per animal
        for (int i = 0; i < 2; i++) {
            if (animal.getRandom().nextBoolean()) {
                animal.spawnAtLocation(new ItemStack(boneItem));
            }
        }
    }

    /**
     * Shears (or anything in {@code #primitivestart:feather_plucker}) on a chicken pluck a feather. Called from the
     * Forge/NeoForge EntityInteract event and from a Fabric mixin on Player#interactOn (the same place Forge fires its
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

        if (!level.isClientSide()) {
            Item featherItem = getItemFromId(PrimitiveStart.config().featherDropItem);
            if (featherItem != Items.AIR) {
                chicken.spawnAtLocation(new ItemStack(featherItem));
            }
            level.playSound(null, chicken, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
            chicken.hurt(chicken.damageSources().generic(), 1.0F);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** Any shears, plus whatever is in {@code #primitivestart:feather_plucker}. */
    private static boolean isFeatherPlucker(ItemStack stack) {
        return stack.getItem() instanceof ShearsItem || stack.is(ModTags.FEATHER_PLUCKERS);
    }

    public static Item getItemFromId(String itemId) {
        ResourceLocation location = ResourceLocation.tryParse(itemId);
        if (location == null) {
            PrimitiveStart.LOGGER.warn("Invalid item id '{}' in the Primitive Start config", itemId);
            return Items.AIR;
        }
        return BuiltInRegistries.ITEM.get(location);
    }
}
