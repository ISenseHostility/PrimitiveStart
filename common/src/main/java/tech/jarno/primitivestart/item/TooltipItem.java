package tech.jarno.primitivestart.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** An item with one extra grey tooltip line, e.g. "Can mine iron ore" on the reinforced and plated pickaxes. */
public class TooltipItem extends Item {

    private final Component tooltip;

    public TooltipItem(Properties properties, String tooltipKey) {
        super(properties);
        this.tooltip = Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(tooltip);
    }
}
