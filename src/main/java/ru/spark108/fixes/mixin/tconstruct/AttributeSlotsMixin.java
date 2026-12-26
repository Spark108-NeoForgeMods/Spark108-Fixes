package ru.spark108.fixes.mixin.tconstruct;

import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "slimeknights.tconstruct.library.modifiers.modules.behavior.AttributeModule", remap = false)
public abstract class AttributeSlotsMixin {
    @ModifyConstant(method = "slotsToIds(Ljava/lang/String;Ljava/util/Collection;)[Lnet/minecraft/resources/ResourceLocation;",
            constant = @Constant(intValue = 6), require = 1, allow = 1, remap = false)
    private static int spark108fixes$slotCount(int original) {
        return EquipmentSlot.values().length;
    }
}
