package ru.spark108.fixes.mixin.worldedit;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.sk89q.worldedit.neoforge.NeoForgePlayer", remap = false)
public abstract class NeoForgePlayerMixin {
    @Unique
    private static final ResourceLocation SPARK108FIXES_CUI = ResourceLocation.fromNamespaceAndPath("worldedit", "cui");

    @Shadow @Final private ServerPlayer player;

    @Inject(method = "dispatchCUIEvent(Lcom/sk89q/worldedit/internal/cui/CUIEvent;)V",
            at = @At("HEAD"), cancellable = true, require = 1, allow = 1, remap = false)
    private void spark108fixes$checkCuiChannel(CallbackInfo ci) {
        // WorldEdit сохраняет режим CUI в сессии, а доступность канала зависит от текущего подключения.
        var listener = player.connection;
        if (listener == null || listener.getConnection().channel() == null || !listener.hasChannel(SPARK108FIXES_CUI)) {
            ci.cancel();
        }
    }
}
