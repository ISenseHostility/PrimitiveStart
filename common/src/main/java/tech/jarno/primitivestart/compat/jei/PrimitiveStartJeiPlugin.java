package tech.jarno.primitivestart.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
    public ResourceLocation getPluginUid() {
        return PrimitiveStart.id("info");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // EMI also imports JEI's pages. From 1.1.11 on it skips mods that have an EMI plugin, but with an older EMI the
        // pages would be there twice.
        if (Balm.isModLoaded("emi")) {
            return;
        }

        for (InfoPage page : InfoPage.all()) {
            registration.addIngredientInfo(page.items().stream().map(ItemStack::new).toList(), VanillaTypes.ITEM_STACK, page.text().toArray(Component[]::new));
        }
    }
}
