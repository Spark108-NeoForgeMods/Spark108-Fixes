package ru.spark108.fixes;

import com.google.gson.JsonParser;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FixesPluginTest {
    private static boolean active(String mixin, Map<String, String> mods, boolean bridge) {
        return FixesPlugin.enabled("ru.spark108.fixes.mixin." + mixin, mods, bridge);
    }

    @Test
    void noTargets() {
        for (String mixin : new String[] {"tconstruct.AttributeSlotsMixin", "client.TinkersGuiUtilMixin",
                "forestry.BaseBlockMixin", "ic2.RecipeManagerMixin", "unknown"}) {
            assertFalse(active(mixin, Map.of(), false));
        }
    }

    @Test
    void selectOnlyMatchingVersions() {
        var tinkers = Map.of("tconstruct", "3.11.2");
        assertTrue(active("tconstruct.AttributeSlotsMixin", tinkers, false));
        assertTrue(active("client.TinkersHeatingStructureRendererMixin", tinkers, false));
        assertFalse(active("forestry.BaseBlockMixin", tinkers, false));
        assertFalse(active("client.TinkersGuiUtilMixin", Map.of("tconstruct", "3.12.0"), false));
        assertTrue(active("forestry.EngineBlockMixin", Map.of("forestry", "3.0.0-alpha10"), false));
        assertFalse(active("forestry.EngineBlockMixin", Map.of("forestry", "3.0.0-alpha11"), false));
    }

    @Test
    void recipesRequireLocalBridgeBaseAndAddon() {
        String mixin = "ic2.RecipeManagerMixin";
        var mods = Map.of("ic2", "21.1.0", "advanced_solar_panels", "1.1.9-1.21.1");
        assertFalse(active(mixin, mods, false));
        assertFalse(active(mixin, Map.of("ic2", "21.1.0"), true));
        assertFalse(active(mixin, Map.of("advanced_solar_panels", "1.1.9-1.21.1"), true));
        assertTrue(active(mixin, mods, true));
    }

    @Test
    void skyblockMixinsRequireTheirTargetsAndSkipTheOldMod() {
        var mods = new java.util.HashMap<String, String>();
        String generation = "skyblock.SkyblockNoiseBasedChunkGeneratorMixin";
        String deletion = "skyblock.SkyblockSavedDataMixin";
        String accessor = "skyblock.DimensionManagerAccessor";
        mods.put("infiniverse", "2.0.1.0");
        assertFalse(active(accessor, mods, false));
        mods.put("skyblockbuilder", "21.1.36");
        assertFalse(active(generation, mods, false));
        mods.put("libx", "1.21.1-6.0.15");
        assertTrue(active(generation, mods, false));
        assertTrue(active(deletion, mods, false));
        assertTrue(active(accessor, mods, false));
        mods.remove("infiniverse");
        assertTrue(active(generation, mods, false));
        assertFalse(active(deletion, mods, false));
        assertFalse(active(accessor, mods, false));
        mods.put("infiniverse", "3.0.0");
        assertFalse(active(accessor, mods, false));
        mods.put("infiniverse", "2.0.1.0");
        mods.put("spark108_skyblockfixes", "1.0.0");
        assertFalse(active(deletion, mods, false));
        assertFalse(active(generation, mods, false));
        mods.remove("spark108_skyblockfixes");
        mods.put("skyblockbuilder", "22.0.0");
        assertFalse(active(generation, mods, false));
    }

    @Test
    void onlyRenameRecipeIds() {
        var json = JsonParser.parseString("""
                {"type":"ic2r:shaped", "key":{"A":[{"item":"ic2r:alloy"},{"item":"minecraft:iron_ingot"}]},
                 "text":"ic2r:alloy", "tag":"ic2r:alloy", "other":{"item":"other:ic2r"}}
                """);
        RecipeIds.adapt(json);
        RecipeIds.adapt(json);
        assertEquals(JsonParser.parseString("""
                {"type":"ic2:shaped", "key":{"A":[{"item":"ic2:alloy"},{"item":"minecraft:iron_ingot"}]},
                 "text":"ic2r:alloy", "tag":"ic2r:alloy", "other":{"item":"other:ic2r"}}
                """), json);
    }
}
