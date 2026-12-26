package ru.spark108.fixes.skyblock;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class SafeFeatureOrder {

    private SafeFeatureOrder() {}

    public static List<FeatureSorter.StepFeatureData> buildFallback(BiomeSource biomeSource) {
        List<Holder<Biome>> biomes = new ArrayList<>(biomeSource.possibleBiomes());
        biomes.sort(Comparator.comparing(SafeFeatureOrder::biomeName));

        int stepCount = biomes.stream()
                .mapToInt(holder -> holder.value().getGenerationSettings().features().size())
                .max()
                .orElse(0);

        List<FeatureSorter.StepFeatureData> result = new ArrayList<>(stepCount);
        for (int step = 0; step < stepCount; step++) {
            Set<PlacedFeature> features = new LinkedHashSet<>();
            for (Holder<Biome> biome : biomes) {
                List<HolderSet<PlacedFeature>> steps = biome.value().getGenerationSettings().features();
                if (step < steps.size()) {
                    steps.get(step).stream().map(Holder::value).forEach(features::add);
                }
            }

            List<PlacedFeature> orderedFeatures = List.copyOf(features);
            result.add(new FeatureSorter.StepFeatureData(orderedFeatures, Util.createIndexIdentityLookup(orderedFeatures)));
        }
        return List.copyOf(result);
    }

    private static String biomeName(Holder<Biome> biome) {
        return biome.unwrapKey()
                .map(key -> key.location().toString())
                .orElse("");
    }
}
