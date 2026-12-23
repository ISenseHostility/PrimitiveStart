package tech.jarno.primitivestart.neoforge.compat;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.forge.REIPluginClient;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import net.minecraft.world.item.ItemStack;
import tech.jarno.primitivestart.compat.InfoPage;

import java.util.List;

/** Info pages in REI. Only REI loads this class, through the annotation. */
@REIPluginClient
public class PrimitiveStartReiPlugin implements REIClientPlugin {

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        for (InfoPage page : InfoPage.all()) {
            registry.add(DefaultInformationDisplay.createFromEntries(EntryIngredients.ofItems(List.of(page.item())), new ItemStack(page.item()).getHoverName())
                    .lines(page.text()));
        }
    }
}
