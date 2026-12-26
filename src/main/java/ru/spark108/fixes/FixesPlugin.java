package ru.spark108.fixes;

import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class FixesPlugin implements IMixinConfigPlugin {
    private final Map<String, String> versions = new HashMap<>();
    private boolean bridge;

    @Override
    public void onLoad(String mixinPackage) {
        var loading = LoadingModList.get();
        for (var mod : loading.getMods()) {
            versions.put(mod.getModId(), mod.getVersion().toString());
        }
        var alias = loading.getModFileById("ic2r");
        bridge = alias != null && Files.isRegularFile(alias.getFile().findResource("META-INF/spark108-ic2-bridge"));
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return enabled(mixinClassName, versions, bridge);
    }

    static boolean enabled(String name, Map<String, String> mods, boolean bridge) {
        String prefix = "ru.spark108.fixes.mixin.";
        if (!name.startsWith(prefix)) return false;
        String suffix = name.substring(prefix.length());
        int separator = suffix.indexOf('.');
        if (separator <= 0) return false;
        return switch (suffix.substring(0, separator)) {
            case "forestry" -> "3.0.0-alpha10".equals(mods.get("forestry"));
            case "skyblock" -> skyblockEnabled(mods) && switch (suffix.substring(separator + 1)) {
                case "SkyblockNoiseBasedChunkGeneratorMixin" -> true;
                case "DimensionManagerAccessor", "SkyblockSavedDataMixin" -> supportsInfiniverse(mods);
                default -> false;
            };
            case "tconstruct", "client" -> "3.11.2".equals(mods.get("tconstruct"));
            case "ic2" -> bridge && "21.1.0".equals(mods.get("ic2"))
                    && mods.entrySet().stream().anyMatch(e -> RecipeIds.supports(e.getKey(), e.getValue()));
            default -> false;
        };
    }

    static boolean skyblockEnabled(Map<String, String> mods) {
        return "21.1.36".equals(mods.get("skyblockbuilder")) && mods.containsKey("libx")
                && !mods.containsKey("spark108_skyblockfixes");
    }

    static boolean supportsInfiniverse(Map<String, String> mods) {
        return "2.0.1.0".equals(mods.get("infiniverse"));
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return List.of(); }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo mixin) {}
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo mixin) {}
}
