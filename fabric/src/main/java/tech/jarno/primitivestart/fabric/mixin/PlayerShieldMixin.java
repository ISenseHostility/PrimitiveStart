package tech.jarno.primitivestart.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.primitivestart.item.BoneShieldItem;

/**
 * Vanilla only wears out {@code minecraft:shield} when it blocks a hit, and an axe always puts that item on cooldown,
 * also when the player blocked with another shield. (Forge and NeoForge look at the shield that is in use, so this is Fabric only.)
 */
@Mixin(Player.class)
public abstract class PlayerShieldMixin {

    @WrapOperation(method = "hurtCurrentlyUsedShield", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean primitivestart$wearOutBoneShield(ItemStack stack, Item item, Operation<Boolean> original) {
        return original.call(stack, item) || (item == Items.SHIELD && stack.getItem() instanceof BoneShieldItem);
    }

    @WrapOperation(method = "disableShield", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"))
    private void primitivestart$disableBoneShield(ItemCooldowns cooldowns, Item item, int ticks, Operation<Void> original) {
        Item used = ((Player) (Object) this).getUseItem().getItem();
        original.call(cooldowns, used instanceof BoneShieldItem ? used : item, ticks);
    }
}
