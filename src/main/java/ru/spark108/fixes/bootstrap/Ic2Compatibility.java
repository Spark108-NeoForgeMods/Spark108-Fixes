package ru.spark108.fixes.bootstrap;

import cpw.mods.modlauncher.api.ITransformer;
import cpw.mods.modlauncher.api.ITransformerVotingContext;
import cpw.mods.modlauncher.api.TargetType;
import cpw.mods.modlauncher.api.TransformerVoteResult;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforgespi.coremod.ICoreMod;
import org.objectweb.asm.tree.ClassNode;
import ru.spark108.fixes.compat.Ic2AddonRemapper;

/** Родительские классы и типы полей нужно связать с API ic2 до применения миксинов. */
public final class Ic2Compatibility implements ICoreMod {
    @Override
    public List<ITransformer<ClassNode>> getTransformers() {
        var mods = LoadingModList.get();
        var bridge = mods.getModFileById("ic2r");
        if (bridge == null || mods.getModFileById("ic2") == null ||
                !Files.isRegularFile(bridge.getFile().findResource("META-INF/spark108-ic2-bridge"))) {
            return List.of();
        }

        Set<ITransformer.Target<ClassNode>> targets = new HashSet<>();
        for (var mod : mods.getMods()) {
            String id = mod.getModId();
            String version = mod.getVersion().toString();
            if (id.equals("advanced_solar_panels") && version.equals("1.1.9-1.21.1")) {
                add(targets,
                    "com.ziqi.advancedsolar.AdvancedSolarPanels",
                    "com.ziqi.advancedsolar.block.tile.TileEntityMolecularTransformer",
                    "com.ziqi.advancedsolar.block.tile.TileEntityQuantumGenerator",
                    "com.ziqi.advancedsolar.block.tile.TileEntitySolarPanel",
                    "com.ziqi.advancedsolar.gui.QuantumGeneratorScreen",
                    "com.ziqi.advancedsolar.gui.SlotChargeItem",
                    "com.ziqi.advancedsolar.item.ModCreativeTabs",
                    "com.ziqi.advancedsolar.item.armor.ItemSolarHelmet$1",
                    "com.ziqi.advancedsolar.item.armor.ItemSolarHelmet",
                    "com.ziqi.advancedsolar.recipe.MTRecipeManager");
            }
            if (id.equals("gravitation_suite") && version.equals("1.0.5-1.21.1")) {
                add(targets,
                    "com.ziqi.gravitation_suite.EventHandlers",
                    "com.ziqi.gravitation_suite.GATabs",
                    "com.ziqi.gravitation_suite.GraviKeys",
                    "com.ziqi.gravitation_suite.Gravisuite",
                    "com.ziqi.gravitation_suite.GravitationSuiteMessages",
                    "com.ziqi.gravitation_suite.client.GravisuiteOverlay",
                    "com.ziqi.gravitation_suite.entity.EntityPlasmaBall",
                    "com.ziqi.gravitation_suite.items.ItemAdvancedChainsaw",
                    "com.ziqi.gravitation_suite.items.ItemAdvancedDrill",
                    "com.ziqi.gravitation_suite.items.ItemAdvancedElectricJetpack",
                    "com.ziqi.gravitation_suite.items.ItemAdvancedNanoChestplate",
                    "com.ziqi.gravitation_suite.items.ItemElectricHoe",
                    "com.ziqi.gravitation_suite.items.ItemGeneralLappack",
                    "com.ziqi.gravitation_suite.items.ItemGraviChestplate",
                    "com.ziqi.gravitation_suite.items.ItemGraviTool",
                    "com.ziqi.gravitation_suite.items.ItemRelocator",
                    "com.ziqi.gravitation_suite.items.ItemVajra",
                    "com.ziqi.gravitation_suite.network.GS_Network",
                    "com.ziqi.gravitation_suite.recipe.ChargeTransferShapedRecipe");
            }
        }
        return targets.isEmpty() ? List.of() : List.of(new AddonTransformer(Set.copyOf(targets)));
    }

    private static void add(Set<ITransformer.Target<ClassNode>> targets, String... names) {
        for (String name : names) targets.add(ITransformer.Target.targetPreClass(name));
    }

    private record AddonTransformer(Set<Target<ClassNode>> targets) implements ITransformer<ClassNode> {
        @Override public TargetType<ClassNode> getTargetType() { return TargetType.PRE_CLASS; }
        @Override public TransformerVoteResult castVote(ITransformerVotingContext context) {
            return TransformerVoteResult.YES;
        }

        @Override
        public ClassNode transform(ClassNode node, ITransformerVotingContext context) {
            Ic2AddonRemapper.remap(node);
            return node;
        }
    }
}
