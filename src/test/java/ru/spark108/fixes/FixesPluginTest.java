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
    void watutIsOptionalAndIndependentOfTinkers() {
        for (String mixin : new String[] {"watut.ScreenDataAccessor", "watut.PlayerStatusManagerClientMixin"}) {
            assertTrue(active(mixin, Map.of("watut", "1.21.0-1.2.7"), false));
            assertFalse(active(mixin, Map.of("tconstruct", "3.11.2"), false));
            assertFalse(active(mixin, Map.of("watut", "1.21.0-1.2.8"), false));
            assertFalse(active(mixin, Map.of(), true));
        }
    }

    @Test
    void compressorFixRequiresExCompressumAndBalm() {
        String mixin = "excompressum.AutoCompressorContainerMixin";
        assertTrue(active(mixin, Map.of("excompressum", "21.1.16.0", "balm", "21.0.68"), false));
        assertFalse(active(mixin, Map.of("balm", "21.0.68"), false));
        assertFalse(active(mixin, Map.of("excompressum", "21.1.16.0"), false));
        assertFalse(active(mixin, Map.of("excompressum", "21.1.17.0", "balm", "21.0.68"), false));
        assertFalse(active(mixin, Map.of(), true));
    }

    @Test
    void worldEditCuiFixOnlyTargetsSupportedWorldEditBuilds() {
        String mixin = "worldedit.NeoForgePlayerMixin";
        assertTrue(active(mixin, Map.of("worldedit", "7.3.8+6939-7d32b45"), false));
        assertTrue(active(mixin, Map.of("worldedit", "7.3.8"), false));
        assertFalse(active(mixin, Map.of(), false));
        assertFalse(active(mixin, Map.of("spark108core", "1.5.0"), false));
        assertFalse(active(mixin, Map.of("worldedit", "7.3.80"), false));
        assertFalse(active(mixin, Map.of("worldedit", "7.3.9"), false));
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
