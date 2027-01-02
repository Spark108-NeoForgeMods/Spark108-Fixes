package ru.spark108.fixes;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Random;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(5)
class WatutFrameDecoderTest {
    private static byte[] compress(byte[] pixels, boolean dictionary) throws IOException {
        var bytes = new ByteArrayOutputStream();
        var deflater = new Deflater(9);
        try {
            if (dictionary) deflater.setDictionary(new byte[] {1, 2, 3, 4});
            try (var stream = new DeflaterOutputStream(bytes, deflater)) {
                stream.write(pixels);
            }
        } finally {
            deflater.end();
        }
        return bytes.toByteArray();
    }

    @Test
    void incompleteFramesDoNotBlockTheNextUpload() throws Exception {
        byte[] pixels = new byte[WatutFrameDecoder.frameBytes(256, 256)];
        new Random(108).nextBytes(pixels);
        byte[] frame = compress(pixels, false);
        var target = ByteBuffer.allocateDirect(pixels.length);
        for (int length : new int[] {0, 1, 31000, frame.length - 1}) {
            assertThrows(DataFormatException.class, () ->
                    WatutFrameDecoder.decode(ByteBuffer.wrap(frame, 0, length), target.clear()));
            WatutFrameDecoder.decode(ByteBuffer.wrap(frame), target.clear());
            assertEquals(ByteBuffer.wrap(pixels), target.flip());
        }
    }

    @Test
    void rejectsWrongSizeDictionaryChecksumAndTrailingBytes() throws Exception {
        var pixels = new byte[1024];
        var frame = compress(pixels, false);
        for (int size : new int[] {1023, 1025}) {
            assertThrows(DataFormatException.class, () ->
                    WatutFrameDecoder.decode(ByteBuffer.wrap(frame), ByteBuffer.allocate(size)));
        }
        var corrupt = frame.clone();
        corrupt[corrupt.length - 1] ^= 1;
        for (var bad : new byte[][] {compress(pixels, true), corrupt, Arrays.copyOf(frame, frame.length + 1)}) {
            assertThrows(DataFormatException.class, () ->
                    WatutFrameDecoder.decode(ByteBuffer.wrap(bad), ByteBuffer.allocate(pixels.length)));
        }
    }

    @Test
    void boundsRgbaMemoryBeforeAllocation() throws Exception {
        assertEquals(3840 * 2160 * 4, WatutFrameDecoder.frameBytes(3840, 2160));
        for (int side : new int[] {0, -1, 8193, Integer.MAX_VALUE}) {
            assertThrows(DataFormatException.class, () -> WatutFrameDecoder.frameBytes(side, 1));
            assertThrows(DataFormatException.class, () -> WatutFrameDecoder.frameBytes(1, side));
        }
        assertThrows(DataFormatException.class, () -> WatutFrameDecoder.frameBytes(8192, 8192));
    }
}
