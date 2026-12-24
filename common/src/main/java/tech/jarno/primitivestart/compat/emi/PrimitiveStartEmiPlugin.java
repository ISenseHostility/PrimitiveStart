package tech.jarno.primitivestart.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.compat.InfoPage;

import java.util.List;

/**
 * Info pages in EMI. Only EMI loads this class: through the annotation on Forge and NeoForge, and through the
 * {@code emi} entrypoint on Fabric.
 */
@EmiEntrypoint
public class PrimitiveStartEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        for (InfoPage page : InfoPage.all()) {
            // The slash marks an id that is not from a recipe file
            registry.addRecipe(new EmiInfoRecipe(List.of(EmiIngredient.of(page.items().stream().map(EmiStack::of).toList())), page.text(), PrimitiveStart.id("/info/" + page.name())));
        }
    }
}
