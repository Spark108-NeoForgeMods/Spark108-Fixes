package ru.spark108.fixes;

import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.LoadingModList;
import org.junit.jupiter.api.Test;
import ru.spark108.fixes.mixin.excompressum.AutoCompressorContainerMixin;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AutoCompressorContainerTest {
    @Test
    void bothExtractionChecksFollowTheCompressorsOutputSlots() {
        // ItemStack.EMPTY needs the Minecraft registries, even without any optional mods installed.
        if (LoadingModList.get() == null) LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();

        var container = new AutoCompressorContainerMixin() {
            @Override
            public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
                return side == Direction.DOWN && slot >= 12 && slot < 24;
            }
        };
        for (int slot = 0; slot < 24; slot++) {
            assertEquals(slot >= 12, container.canExtractItem(slot), "Balm slot " + slot);
            assertEquals(slot >= 12, container.canTakeItem(null, slot, ItemStack.EMPTY), "Container slot " + slot);
        }
    }
}
