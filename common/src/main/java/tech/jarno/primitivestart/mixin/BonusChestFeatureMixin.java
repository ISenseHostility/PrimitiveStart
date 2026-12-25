package tech.jarno.primitivestart.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.BonusChestFeature;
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
    private static final ResourceLocation primitivestart$BONUS_CHEST = PrimitiveStart.id("chests/bonus_chest");

    @ModifyArg(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/RandomizableContainerBlockEntity;setLootTable(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/resources/ResourceLocation;)V"))
    private ResourceLocation primitivestart$ownBonusChest(ResourceLocation vanilla) {
        return PrimitiveStart.config().primitiveBonusChest ? primitivestart$BONUS_CHEST : vanilla;
    }
}
