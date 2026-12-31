package tech.jarno.primitivestart;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Vanilla's copper tools are about as good as the reinforced ones, so they let a player skip those. While
 * {@code craftableCopperTools} is off, {@code RecipeManagerMixin} leaves their recipes out. Recipes under another id, like
 * those of a modpack, stay.
 */
public final class CopperTools {

    private static final Set<Identifier> RECIPES = Stream.of("sword", "pickaxe", "axe", "shovel", "hoe", "spear")
            .map(tool -> Identifier.withDefaultNamespace("copper_" + tool))
            .collect(Collectors.toUnmodifiableSet());

    private CopperTools() {
    }

    public static boolean isRecipeEnabled(ResourceKey<Recipe<?>> recipe) {
        return PrimitiveStart.config().craftableCopperTools || !RECIPES.contains(recipe.identifier());
    }
}
