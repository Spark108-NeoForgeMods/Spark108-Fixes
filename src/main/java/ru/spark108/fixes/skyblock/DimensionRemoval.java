package ru.spark108.fixes.skyblock;

import net.commoble.infiniverse.api.InfiniverseAPI;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import ru.spark108.fixes.mixin.skyblock.DimensionManagerAccessor;

/** Загружается только при удалении отдельных измерений Infiniverse. */
final class DimensionRemoval {
    private DimensionRemoval() {}

    static void enqueue(ResourceKey<Level> dimension) {
        // Публичный метод принудительно сохраняет чанки в серверном тике.
        var manager = (DimensionManagerAccessor) InfiniverseAPI.get();
        manager.spark108$getLevelsPendingUnregistration().add(dimension);
    }
}
