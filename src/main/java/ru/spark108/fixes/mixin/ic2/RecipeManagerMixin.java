package ru.spark108.fixes.mixin.ic2;

import com.google.gson.JsonElement;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.loading.LoadingModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.spark108.fixes.RecipeIds;

@Mixin(value = RecipeManager.class, remap = false)
public abstract class RecipeManagerMixin {
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;"
            + "Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"), remap = false)
    private void spark108fixes$recipeIds(Map<ResourceLocation, JsonElement> recipes,
            ResourceManager resources, ProfilerFiller profiler, CallbackInfo ci) {
        for (var mod : LoadingModList.get().getMods()) {
            String namespace = mod.getModId();
            String version = mod.getVersion().toString();
            if (RecipeIds.supports(namespace, version)) {
                for (var entry : recipes.entrySet()) {
                    if (entry.getKey().getNamespace().equals(namespace)) RecipeIds.adapt(entry.getValue());
                }
            }
        }
    }
}
