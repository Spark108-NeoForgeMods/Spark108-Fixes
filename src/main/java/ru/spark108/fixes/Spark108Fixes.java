package ru.spark108.fixes;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModList;
import ru.spark108.fixes.skyblock.SafeIslandDeletion;

import java.util.HashMap;

@Mod("spark108fixes")
public final class Spark108Fixes {
    public Spark108Fixes() {
        var versions = new HashMap<String, String>();
        for (var mod : ModList.get().getMods()) {
            versions.put(mod.getModId(), mod.getVersion().toString());
        }
        if (FixesPlugin.skyblockEnabled(versions)) {
            SafeIslandDeletion.register(FixesPlugin.supportsInfiniverse(versions));
        }
    }
}
