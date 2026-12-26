package ru.spark108.fixes.mixin.client;

import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity", remap = false)
public interface TinkersHeatingStructureAccessor {
    @Invoker(value = "getRenderBoundingBox", remap = false)
    AABB spark108fixes$getStructureRenderBounds();
}
