package tech.jarno.primitivestart.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.compat.InfoPage;

/**
 * Info pages in JEI. Only JEI loads this class: through the annotation on Forge and NeoForge, and through the
 * {@code jei_mod_plugin} entrypoint on Fabric.
 */
@JeiPlugin
public class PrimitiveStartJeiPlugin implements IModPlugin {

    @Override
    public Identifier getPluginUid() {
        return PrimitiveStart.id("info");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (InfoPage page : InfoPage.all()) {
            registration.addIngredientInfo(page.items().stream().map(ItemStack::new).toList(), VanillaTypes.ITEM_STACK, page.text().toArray(Component[]::new));
        }
    }
}
