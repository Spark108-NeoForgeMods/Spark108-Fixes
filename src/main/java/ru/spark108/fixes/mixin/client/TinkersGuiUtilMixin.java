package ru.spark108.fixes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "slimeknights.tconstruct.library.client.GuiUtil", remap = false)
public abstract class TinkersGuiUtilMixin {
    // В Minecraft 1.21.1 getU и getV принимают долю спрайта от 0 до 1.
    // Сохраняем расчёт доли для неполных плиток, убирая старый множитель 16 по обеим осям.
    @ModifyConstant(
            method = "renderTiledTextureAtlas(Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;"
                    + "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIIIZ)V",
            constant = @Constant(floatValue = 16.0F),
            require = 2,
            expect = 2,
            allow = 2,
            remap = false
    )
    private static float spark108fixes$normalizeSpriteScale(float original) {
        return 1.0F;
    }
}
