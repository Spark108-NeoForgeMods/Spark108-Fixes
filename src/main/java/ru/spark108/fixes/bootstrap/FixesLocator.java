package ru.spark108.fixes.bootstrap;

import cpw.mods.jarhandling.JarContents;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.neoforged.neoforgespi.locating.IDependencyLocator;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.IncompatibleFileReporting;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;

/** Регистрация происходит до проверки обязательных зависимостей NeoForge. */
public final class FixesLocator implements IDependencyLocator {
    @Override
    public void scanMods(List<IModFile> files, IDiscoveryPipeline pipeline) {
        Map<String, String> versions = new HashMap<>();
        for (var file : files) {
            for (var mod : file.getModInfos()) {
                versions.put(mod.getModId(), mod.getVersion().toString());
            }
        }
        addEmbedded(pipeline, "spark108fixes.jar");
        if (needsBridge(versions)) {
            addEmbedded(pipeline, "spark108-ic2-bridge.jar");
        }
    }

    static boolean needsBridge(Map<String, String> mods) {
        return !mods.containsKey("ic2r") && "21.1.0".equals(mods.get("ic2"))
                && ("1.0.5-1.21.1".equals(mods.get("gravitation_suite"))
                    || "1.1.9-1.21.1".equals(mods.get("advanced_solar_panels")));
    }

    private void addEmbedded(IDiscoveryPipeline pipeline, String file) {
        try {
            var url = Objects.requireNonNull(getClass().getResource("/META-INF/spark108/" + file), file);
            Path path = Path.of(url.toURI());
            var uri = URI.create("jij:" + path.toAbsolutePath().toUri().getRawSchemeSpecificPart()).normalize();
            // Файловая система принадлежит загруженному модулю до выхода из игры.
            var fs = FileSystems.newFileSystem(uri, Map.of("packagePath", path));
            pipeline.addJarContent(JarContents.of(fs.getPath("/")),
                    ModFileDiscoveryAttributes.DEFAULT.withDependencyLocator(this),
                    IncompatibleFileReporting.ERROR);
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("Не удалось загрузить " + file, e);
        }
    }
}
