package tech.jarno.primitivestart.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.BonusChestFeature;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import tech.jarno.primitivestart.PrimitiveStart;

/**
 * Vanilla's bonus chest always holds an axe, which skips the start this mod is about. While {@code primitiveBonusChest}
 * is on, the chest gets its own loot table, so vanilla's stays as it is for the config switch and for other mods.
 */
@Mixin(BonusChestFeature.class)
public abstract class BonusChestFeatureMixin {

    @Unique
    private static final ResourceKey<LootTable> primitivestart$BONUS_CHEST = ResourceKey.create(Registries.LOOT_TABLE, PrimitiveStart.id("chests/bonus_chest"));

    @ModifyArg(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/RandomizableContainer;setBlockEntityLootTable(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/resources/ResourceKey;)V"))
    private ResourceKey<LootTable> primitivestart$ownBonusChest(ResourceKey<LootTable> vanilla) {
        return PrimitiveStart.config().primitiveBonusChest ? primitivestart$BONUS_CHEST : vanilla;
    }
}
