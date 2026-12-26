package ru.spark108.fixes.mixin.skyblock;

import de.melanx.skyblockbuilder.data.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.spark108.fixes.skyblock.SafeIslandDeletion;

@Pseudo
@Mixin(targets = "de.melanx.skyblockbuilder.data.SkyblockSavedData$MultiWorldImpl", remap = false)
public abstract class SkyblockSavedDataMixin {

    @Inject(method = "onTeamDeleted", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void deferDimensionRemoval(Team team, CallbackInfo ci) {
        if (SafeIslandDeletion.shouldDeferDimensionRemoval(team)) {
            ci.cancel();
        }
    }
}
