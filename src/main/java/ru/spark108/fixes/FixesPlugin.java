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
            case "worldedit" -> {
                String version = mods.getOrDefault("worldedit", "");
                yield version.equals("7.3.8") || version.startsWith("7.3.8+");
            }
            case "excompressum" -> "21.1.16.0".equals(mods.get("excompressum")) && mods.containsKey("balm");
            case "watut" -> "1.21.0-1.2.7".equals(mods.get("watut"));
            case "forestry" -> "3.0.0-alpha10".equals(mods.get("forestry"));
            case "tconstruct", "client" -> "3.11.2".equals(mods.get("tconstruct"));
            case "ic2" -> bridge && "21.1.0".equals(mods.get("ic2"))
                    && mods.entrySet().stream().anyMatch(e -> RecipeIds.supports(e.getKey(), e.getValue()));
            default -> false;
        };
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return List.of(); }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo mixin) {}
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo mixin) {}
}
