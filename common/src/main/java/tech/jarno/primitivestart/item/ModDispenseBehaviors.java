package tech.jarno.primitivestart.item;

import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/** Vanilla only registers dispenser behaviours for its own arrows and shears. */
public final class ModDispenseBehaviors {

    private ModDispenseBehaviors() {
    }

    public static void initialize() {
        for (Item arrow : new Item[]{ModItems.boneArrow, ModItems.reinforcedBoneArrow, ModItems.platedBoneArrow}) {
            DispenserBlock.registerBehavior(arrow, new AbstractProjectileDispenseBehavior() {
                @Override
                protected Projectile getProjectile(Level level, Position position, ItemStack stack) {
                    return ((BoneArrowItem) stack.getItem()).createArrow(level, position.x(), position.y(), position.z());
                }
            });
        }

        for (Item shears : new Item[]{ModItems.boneShears, ModItems.reinforcedBoneShears, ModItems.platedBoneShears}) {
            DispenserBlock.registerBehavior(shears, new ShearsDispenseItemBehavior());
        }
    }
}
