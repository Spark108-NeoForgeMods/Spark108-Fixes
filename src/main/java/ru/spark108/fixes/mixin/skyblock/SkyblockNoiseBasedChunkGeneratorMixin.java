package ru.spark108.fixes.mixin.skyblock;

import com.mojang.logging.LogUtils;
import de.melanx.skyblockbuilder.world.chunkgenerators.SkyblockNoiseBasedChunkGenerator;
import net.minecraft.world.level.biome.FeatureSorter;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.spark108.fixes.skyblock.SafeFeatureOrder;

import java.util.List;
import java.util.function.Supplier;

@Pseudo
@Mixin(targets = "de.melanx.skyblockbuilder.world.chunkgenerators.SkyblockNoiseBasedChunkGenerator", remap = false)
public abstract class SkyblockNoiseBasedChunkGeneratorMixin {

    @Unique
    private static final Logger SPARK108$LOGGER = LogUtils.getLogger();

    @Unique
    private List<FeatureSorter.StepFeatureData> spark108$fallbackFeatures;

    @Redirect(
            method = "applyBiomeDecoration",
            at = @At(value = "INVOKE", target = "Ljava/util/function/Supplier;get()Ljava/lang/Object;", ordinal = 0),
            require = 1,
            remap = false
    )
    private Object spark108$getFeaturesWithoutOrderCrash(Supplier<?> supplier) {
        if (this.spark108$fallbackFeatures != null) {
            return this.spark108$fallbackFeatures;
        }

        try {
            return supplier.get();
        } catch (IllegalStateException exception) {
            SkyblockNoiseBasedChunkGenerator generator = (SkyblockNoiseBasedChunkGenerator) (Object) this;
            this.spark108$fallbackFeatures = SafeFeatureOrder.buildFallback(generator.getBiomeSource());
            SPARK108$LOGGER.warn(
                    "Feature order cycle in SkyblockBuilder dimension {}. Using deterministic fallback order so island generation can continue: {}",
                    generator.getDimension().location(),
                    exception.getMessage()
            );
            return this.spark108$fallbackFeatures;
        }
    }
}
