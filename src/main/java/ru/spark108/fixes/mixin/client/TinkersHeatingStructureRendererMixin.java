package ru.spark108.fixes.mixin.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "slimeknights.tconstruct.smeltery.client.render.HeatingStructureBlockEntityRenderer", remap = false)
public abstract class TinkersHeatingStructureRendererMixin implements BlockEntityRenderer<BlockEntity> {
    @Override
    public AABB getRenderBoundingBox(BlockEntity blockEntity) {
        // NeoForge запрашивает границы у рендерера. Контроллер TConstruct уже хранит
        // границы полости, а для несобранной конструкции возвращает свой блок.
        if (blockEntity instanceof TinkersHeatingStructureAccessor controller) {
            return controller.spark108fixes$getStructureRenderBounds();
        }
        return BlockEntityRenderer.super.getRenderBoundingBox(blockEntity);
    }
}
