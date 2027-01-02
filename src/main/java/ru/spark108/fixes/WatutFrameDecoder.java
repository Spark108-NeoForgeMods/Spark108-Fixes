package ru.spark108.fixes;

import java.nio.ByteBuffer;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public final class WatutFrameDecoder {
    // Учитываем полноэкранный режим вплоть до 8K, ограничиваем размер выделения по сетевым данным.
    private static final int MAX_SIDE = 8192;
    private static final int MAX_PIXELS = 8192 * 4320;

    private WatutFrameDecoder() {}

    public static int frameBytes(int width, int height) throws DataFormatException {
        if (width <= 0 || height <= 0 || width > MAX_SIDE || height > MAX_SIDE || width * height > MAX_PIXELS) {
            throw new DataFormatException("Invalid WATUT frame dimensions: " + width + "x" + height);
        }
        return width * height * 4;
    }

    public static void decode(ByteBuffer compressed, ByteBuffer destination) throws DataFormatException {
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(compressed);
            while (!inflater.finished()) {
                // После последнего пикселя zlib может ещё потребоваться прочитать контрольную сумму.
                boolean full = !destination.hasRemaining();
                int count = full ? inflater.inflate(new byte[1]) : inflater.inflate(destination);
                if (full && count != 0) {
                    throw new DataFormatException("Oversized WATUT frame");
                }
                if (count == 0 && !inflater.finished()) {
                    throw new DataFormatException(inflater.needsDictionary()
                            ? "Unexpected WATUT compression dictionary" : "Incomplete WATUT frame");
                }
            }
            if (destination.hasRemaining() || inflater.getRemaining() != 0) {
                throw new DataFormatException("Wrong WATUT frame length");
            }
        } finally {
            inflater.end();
        }
    }
}
