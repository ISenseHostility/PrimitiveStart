package tech.jarno.primitivestart.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Exists because the vanilla constructor is protected, and to give the reinforced and plated pickaxes one extra grey
 * tooltip line ("Can mine iron ore").
 */
public class ModPickaxeItem extends PickaxeItem {

    @Nullable
    private final Component tooltip;

    public ModPickaxeItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        this(tier, attackDamage, attackSpeed, properties, null);
    }

    public ModPickaxeItem(Tier tier, int attackDamage, float attackSpeed, Properties properties, @Nullable String tooltipKey) {
        super(tier, attackDamage, attackSpeed, properties);
        this.tooltip = tooltipKey == null ? null : Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltipComponents, flag);
        if (tooltip != null) {
            tooltipComponents.add(tooltip);
        }
    }
}
