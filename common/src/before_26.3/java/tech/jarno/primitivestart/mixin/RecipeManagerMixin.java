package tech.jarno.primitivestart.mixin;

import com.google.common.collect.Iterables;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import tech.jarno.primitivestart.CopperTools;

/** Leaves the recipes of vanilla's copper tools out while {@code craftableCopperTools} is off, each time recipes load. */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

    @ModifyArg(method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Lnet/minecraft/world/item/crafting/RecipeMap;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeMap;create(Ljava/lang/Iterable;)Lnet/minecraft/world/item/crafting/RecipeMap;"))
    private Iterable<RecipeHolder<?>> primitivestart$withoutCopperTools(Iterable<RecipeHolder<?>> recipes) {
        return Iterables.filter(recipes, recipe -> CopperTools.isRecipeEnabled(recipe.id()));
    }
}
