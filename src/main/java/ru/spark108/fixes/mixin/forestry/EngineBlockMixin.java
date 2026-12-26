package ru.spark108.fixes.mixin.forestry;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "forestry.core.content.energy.blocks.EngineBlock", remap = false)
public abstract class EngineBlockMixin {
    @Redirect(
            method = "<clinit>()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/properties/EnumProperty;"
                            + "create(Ljava/lang/String;Ljava/lang/Class;[Ljava/lang/Enum;)"
                            + "Lnet/minecraft/world/level/block/state/properties/EnumProperty;",
                    remap = false
            ),
            remap = false,
            require = 1,
            allow = 1
    )
    private static EnumProperty<Direction> spark108fixes$createVerticalFacing(
            String name, Class<Direction> type, Enum<?>[] values) {
        return DirectionProperty.create(name, (Direction[]) values);
    }
}
