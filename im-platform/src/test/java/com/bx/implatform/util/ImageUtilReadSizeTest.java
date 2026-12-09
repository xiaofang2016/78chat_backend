package com.bx.implatform.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ImageUtilReadSizeTest {

    @Test
    void pngHeaderStillGivesSizeWhenPixelsAreUnreadable() {
        byte[] png = new byte[] {
            (byte) 0x89, 'P', 'N', 'G', 0x0d, 0x0a, 0x1a, 0x0a,
            0, 0, 0, 13,
            'I', 'H', 'D', 'R',
            0, 0, 0x04, 0x00,
            0, 0, 0x03, 0x00,
            8, 2, 0, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 4,
            'I', 'D', 'A', 'T',
            1, 2, 3, 4
        };
        int[] size = ImageUtil.readSize(png);
        assertNotNull(size);
        assertArrayEquals(new int[] {1024, 768}, size);
    }

    @Test
    void jpegFrameGivesSize() {
        byte[] jpeg = new byte[] {
            (byte) 0xff, (byte) 0xd8,
            (byte) 0xff, (byte) 0xc0,
            0, 11,
            8,
            0x01, (byte) 0x90,
            0x02, (byte) 0x80,
            1, 0x11, 0,
            0
        };
        int[] size = ImageUtil.readSize(jpeg);
        assertNotNull(size);
        assertArrayEquals(new int[] {640, 400}, size);
    }

    @Test
    void pastedPngWithoutSuffixIsStillPng() {
        byte[] png = new byte[] {
            (byte) 0x89, 'P', 'N', 'G', 0x0d, 0x0a, 0x1a, 0x0a,
            0, 0, 0, 0
        };
        assertEquals("png", ImageUtil.imageExtension("blob", "application/octet-stream", png));
        assertEquals("png", ImageUtil.imageExtension(null, "image/png; charset=binary", new byte[0]));
        assertEquals("jpg", ImageUtil.imageExtension("a.JPEG", null, new byte[0]));
        assertNull(ImageUtil.imageExtension("notes.txt", "text/plain", "hello".getBytes()));
    }
}
