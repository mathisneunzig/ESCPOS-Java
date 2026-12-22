package de.neunziglabs.escpos;

import java.nio.charset.StandardCharsets;

final class TestBytes {
    private TestBytes() {
    }

    static boolean contains(byte[] haystack, int... needle) {
        outer:
        for (int i = 0; i <= haystack.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != (byte) needle[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    static String latin1(byte[] bytes) {
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }
}
