package tech.jarno.primitivestart.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import tech.jarno.primitivestart.CopperTools;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Leaves the recipes of vanilla's copper tools out while {@code craftableCopperTools} is off, each time recipes load.
 * Since Minecraft 26.3 recipes are a registry. They stay in there, because vanilla's advancements refer to them, but the
 * recipe manager, which everything that crafts asks, doesn't get to see them.
 */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeMap;create(Lnet/minecraft/core/HolderLookup;)Lnet/minecraft/world/item/crafting/RecipeMap;"))
    private HolderLookup<Recipe<?>> primitivestart$withoutCopperTools(HolderLookup<Recipe<?>> recipes) {
        return new HolderLookup<>() {
            @Override
            public Stream<Holder.Reference<Recipe<?>>> listElements() {
                return recipes.listElements().filter(recipe -> CopperTools.isRecipeEnabled(recipe.key()));
            }

            @Override
            public Stream<HolderSet.Named<Recipe<?>>> listTags() {
                return recipes.listTags();
            }

            @Override
            public Optional<Holder.Reference<Recipe<?>>> get(ResourceKey<Recipe<?>> key) {
                return CopperTools.isRecipeEnabled(key) ? recipes.get(key) : Optional.empty();
            }

            @Override
            public Optional<HolderSet.Named<Recipe<?>>> get(TagKey<Recipe<?>> tag) {
                return recipes.get(tag);
            }
        };
    }
}
