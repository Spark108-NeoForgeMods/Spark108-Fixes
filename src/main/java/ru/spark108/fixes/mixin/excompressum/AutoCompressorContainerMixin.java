package ru.spark108.fixes.mixin.excompressum;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Общий контейнер автоматизации обоих компрессоров. Меню игрока использует отдельный инвентарь. */
@Pseudo
@Mixin(targets = "net.blay09.mods.excompressum.block.entity.AutoCompressorBlockEntity$2", remap = false)
public abstract class AutoCompressorContainerMixin {
    @Shadow
    public abstract boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side);

    // BalmInvWrapper вызывает этот метод и для симуляции, и для реальной выдачи.
    // У компрессора проверка нижней грани уже учитывает точный диапазон выходных слотов.
    public boolean canExtractItem(int slot) {
        return canTakeItemThroughFace(slot, ItemStack.EMPTY, Direction.DOWN);
    }

    public boolean canTakeItem(Container destination, int slot, ItemStack stack) {
        return canTakeItemThroughFace(slot, stack, Direction.DOWN);
    }
}
