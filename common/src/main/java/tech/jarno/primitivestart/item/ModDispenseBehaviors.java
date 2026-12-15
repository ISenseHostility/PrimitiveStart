package tech.jarno.primitivestart.item;

import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DispenserBlock;

/** Vanilla only registers dispenser behaviours for its own arrows and shears. */
public final class ModDispenseBehaviors {

    private ModDispenseBehaviors() {
    }

    public static void initialize() {
        for (Item arrow : new Item[]{ModItems.boneArrow, ModItems.reinforcedBoneArrow, ModItems.platedBoneArrow}) {
            // Uses BoneArrowItem#asProjectile
            DispenserBlock.registerProjectileBehavior(arrow);
        }

        for (Item shears : new Item[]{ModItems.boneShears, ModItems.reinforcedBoneShears, ModItems.platedBoneShears}) {
            DispenserBlock.registerBehavior(shears, new ShearsDispenseItemBehavior());
        }
    }
}
