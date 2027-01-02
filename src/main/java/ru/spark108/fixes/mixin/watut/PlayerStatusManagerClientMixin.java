package ru.spark108.fixes.mixin.watut;

import java.nio.ByteBuffer;
import java.util.zip.DataFormatException;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.spark108.fixes.WatutFrameDecoder;

@Pseudo
@Mixin(targets = "com.corosus.watut.PlayerStatusManagerClient", remap = false)
public abstract class PlayerStatusManagerClientMixin {
    private static final String RECEIVE = "receiveAny(Ljava/util/UUID;Lnet/minecraft/nbt/CompoundTag;)V";

    // WATUT меняет размеры до получения последней части. Старый буфер нельзя копировать с новыми размерами.
    @Redirect(method = RECEIVE, at = @At(value = "INVOKE",
            target = "Lcom/corosus/watut/client/screen/ScreenData;setWidth(I)V"), require = 1, allow = 1)
    private void spark108fixes$beginPacket(@Coerce Object screen, int width) {
        var data = (ScreenDataAccessor) screen;
        data.spark108fixes$ready().set(false);
        data.spark108fixes$markForRender(false);
        // У нового ScreenData индекс равен нулю даже при отсутствии первой части кадра.
        if (data.spark108fixes$partial() == null) data.spark108fixes$setIndex(-1);
        data.spark108fixes$setWidth(width);
    }

    // Обе ветки receiveAny публикуют результат только при нормальном возврате из decompress.
    @Redirect(method = RECEIVE, at = @At(value = "INVOKE",
            target = "Lcom/corosus/watut/client/screen/RenderHelper;decompress("
                    + "Lcom/corosus/watut/client/screen/ScreenData;Ljava/nio/ByteBuffer;I)Ljava/nio/ByteBuffer;"),
            require = 2, allow = 2)
    private ByteBuffer spark108fixes$decode(@Coerce Object screen, ByteBuffer input, int compressedCapacity)
            throws DataFormatException {
        var data = (ScreenDataAccessor) screen;
        // Размер из пакета означает ёмкость сжатого буфера. В текстуру копируется ровно width × height × 4.
        data.spark108fixes$setIndex(-1);
        data.spark108fixes$setPartial(null);
        int size = WatutFrameDecoder.frameBytes(data.spark108fixes$width(), data.spark108fixes$height());
        ByteBuffer old = data.spark108fixes$buffer();
        ByteBuffer output = old == null || old.capacity() < size ? MemoryUtil.memAlloc(size) : old;
        try {
            WatutFrameDecoder.decode(input, output.clear().limit(size));
        } catch (DataFormatException ex) {
            if (output != old) MemoryUtil.memFree(output);
            throw ex;
        }
        if (output != old) {
            data.spark108fixes$setBuffer(output);
            if (old != null) MemoryUtil.memFree(old);
        }
        return output.flip();
    }

    @Redirect(method = RECEIVE, at = @At(value = "INVOKE", target = "Ljava/lang/Exception;printStackTrace()V"),
            require = 2, allow = 2)
    private void spark108fixes$logDroppedFrame(Exception ex) {
        if (ex instanceof DataFormatException) {
            System.getLogger("Spark108-Fixes").log(System.Logger.Level.DEBUG, ex.getMessage());
        } else {
            ex.printStackTrace();
        }
    }
}
