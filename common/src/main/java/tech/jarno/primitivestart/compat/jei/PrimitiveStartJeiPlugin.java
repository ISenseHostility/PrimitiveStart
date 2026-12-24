package tech.jarno.primitivestart.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import tech.jarno.primitivestart.PrimitiveStart;
import tech.jarno.primitivestart.compat.InfoPage;

/**
 * Info pages in JEI. Only JEI loads this class: through the annotation on Forge and NeoForge, and through the
 * {@code jei_mod_plugin} entrypoint on Fabric. EMI can import JEI's pages, but it skips the plugins of mods that have an
 * EMI plugin of their own, so with both installed the pages are there once.
 */
@JeiPlugin
public class PrimitiveStartJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return PrimitiveStart.id("info");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (InfoPage page : InfoPage.all()) {
            registration.addIngredientInfo(page.items().stream().map(ItemStack::new).toList(), VanillaTypes.ITEM_STACK, page.text().toArray(Component[]::new));
        }
    }
}
