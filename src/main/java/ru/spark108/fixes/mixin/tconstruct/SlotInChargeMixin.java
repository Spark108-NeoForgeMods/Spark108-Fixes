package ru.spark108.fixes.mixin.tconstruct;

import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "slimeknights.tconstruct.library.modifiers.modules.technical.SlotInChargeModule$SlotInCharge", remap = false)
public abstract class SlotInChargeMixin {
    @ModifyConstant(method = "<init>()V",
            constant = @Constant(intValue = 6), require = 1, allow = 1, remap = false)
    private int spark108fixes$slotCount(int original) {
        return EquipmentSlot.values().length;
    }
}
