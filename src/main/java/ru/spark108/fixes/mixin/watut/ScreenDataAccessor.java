package ru.spark108.fixes.mixin.watut;

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.corosus.watut.client.screen.ScreenData", remap = false)
public interface ScreenDataAccessor {
    @Accessor("width") int spark108fixes$width();
    @Accessor("height") int spark108fixes$height();
    @Invoker("setWidth") void spark108fixes$setWidth(int width);
    @Accessor("isBufferReady") AtomicBoolean spark108fixes$ready();
    @Invoker("markNeedsNewRenderFromPixelData") void spark108fixes$markForRender(boolean value);
    @Accessor("decompressionBuffer") ByteBuffer spark108fixes$buffer();
    @Accessor("decompressionBuffer") void spark108fixes$setBuffer(ByteBuffer buffer);
    @Accessor("texturePixelDataPartial") byte[] spark108fixes$partial();
    @Accessor("texturePixelDataPartial") void spark108fixes$setPartial(byte[] bytes);
    @Accessor("lastIndexReceived") void spark108fixes$setIndex(int index);
}
