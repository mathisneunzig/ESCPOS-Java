package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/**
 * Low-level ESC/POS commands. Every method returns the bytes of exactly one
 * command; add them to a document with {@link POSDocument#raw(byte[])} when
 * the high-level API does not cover something.
 */
public final class POSCommand {
    public static final byte NUL = 0x00;
    public static final byte HT = 0x09;
    public static final byte LF = 0x0A;
    public static final byte FF = 0x0C;
    public static final byte CR = 0x0D;
    public static final byte DLE = 0x10;
    public static final byte CAN = 0x18;
    public static final byte ESC = 0x1B;
    public static final byte FS = 0x1C;
    public static final byte GS = 0x1D;

    /** Version 1 constant: LF. */
    public static final byte LINE_FEED = LF;

    private POSCommand() {
    }

    static int check(int value, int min, int max, String name) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " must be between " + min + " and " + max + ", got " + value);
        }
        return value;
    }

    private static byte[] b(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            out[i] = (byte) values[i];
        }
        return out;
    }

    private static byte[] paren(char letter, byte[] payload) {
        if (payload.length > 0xFFFF) {
            throw new IllegalArgumentException("Command payload too large (" + payload.length + " bytes)");
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(payload.length + 5);
        out.writeBytes(b(GS, '(', letter, payload.length & 0xFF, (payload.length >> 8) & 0xFF));
        out.writeBytes(payload);
        return out.toByteArray();
    }

    // --- Printer control --------------------------------------------------

    public static byte[] initialize() { return b(ESC, '@'); }
    public static byte[] cancel() { return b(CAN); }
    public static byte[] lineFeed() { return b(LF); }
    public static byte[] carriageReturn() { return b(CR); }
    public static byte[] horizontalTab() { return b(HT); }
    public static byte[] formFeed() { return b(FF); }
    public static byte[] feedLines(int lines) { return b(ESC, 'd', check(lines, 0, 255, "lines")); }
    public static byte[] feedDots(int dots) { return b(ESC, 'J', check(dots, 0, 255, "dots")); }
    public static byte[] reverseFeedLines(int lines) { return b(ESC, 'e', check(lines, 0, 255, "lines")); }
    public static byte[] enablePanelButtons(boolean enabled) { return b(ESC, 'c', '5', enabled ? 0 : 1); }

    // --- Character formatting ---------------------------------------------

    public static byte[] bold(boolean on) { return b(ESC, 'E', on ? 1 : 0); }
    public static byte[] doubleStrike(boolean on) { return b(ESC, 'G', on ? 1 : 0); }
    public static byte[] underline(POSUnderline mode) { return b(ESC, '-', mode.getValue()); }
    public static byte[] font(POSFont font) { return b(ESC, 'M', font.getValue()); }

    /** Character size: width and height multipliers from 1 to 8. */
    public static byte[] size(int width, int height) {
        return b(GS, '!', ((check(width, 1, 8, "width") - 1) << 4) | (check(height, 1, 8, "height") - 1));
    }

    public static byte[] printMode(int mask) { return b(ESC, '!', check(mask, 0, 255, "mode")); }
    public static byte[] invert(boolean on) { return b(GS, 'B', on ? 1 : 0); }
    public static byte[] upsideDown(boolean on) { return b(ESC, '{', on ? 1 : 0); }
    public static byte[] rotate90(boolean on) { return b(ESC, 'V', on ? 1 : 0); }
    public static byte[] smoothing(boolean on) { return b(GS, 'b', on ? 1 : 0); }
    public static byte[] color(POSColor color) { return b(ESC, 'r', color.getValue()); }
    public static byte[] characterSpacing(int dots) { return b(ESC, ' ', check(dots, 0, 255, "spacing")); }
    public static byte[] lineSpacing(int dots) { return b(ESC, '3', check(dots, 0, 255, "line spacing")); }
    public static byte[] defaultLineSpacing() { return b(ESC, '2'); }
    public static byte[] codePage(int id) { return b(ESC, 't', check(id, 0, 255, "code page")); }
    public static byte[] characterSet(POSCharacterSet set) { return b(ESC, 'R', set.getValue()); }
    public static byte[] kanjiMode(boolean on) { return b(FS, on ? '&' : '.'); }

    // --- Layout -----------------------------------------------------------

    public static byte[] align(POSTextAlignment alignment) { return b(ESC, 'a', alignment.getValue()); }
    public static byte[] leftMargin(int dots) { check(dots, 0, 0xFFFF, "margin"); return b(GS, 'L', dots & 0xFF, dots >> 8); }
    public static byte[] printAreaWidth(int dots) { check(dots, 0, 0xFFFF, "width"); return b(GS, 'W', dots & 0xFF, dots >> 8); }
    public static byte[] absolutePosition(int dots) { check(dots, 0, 0xFFFF, "position"); return b(ESC, '$', dots & 0xFF, dots >> 8); }

    public static byte[] relativePosition(int dots) {
        check(dots, -32768, 32767, "position");
        int v = dots & 0xFFFF;
        return b(ESC, '\\', v & 0xFF, v >> 8);
    }

    /** ESC D: horizontal tab stops in characters (ascending, at most 32). */
    public static byte[] tabPositions(int... positions) {
        byte[] out = new byte[positions.length + 3];
        out[0] = ESC;
        out[1] = 'D';
        for (int i = 0; i < positions.length; i++) {
            out[i + 2] = (byte) check(positions[i], 1, 255, "tab position");
        }
        return out;
    }

    // --- Paper ------------------------------------------------------------

    public static byte[] cut(POSCutMode mode) { return b(GS, 'V', mode.getValue()); }

    /** Feed {@code feed} motion units, then cut. */
    public static byte[] feedAndCut(POSCutMode mode, int feed) { return b(GS, 'V', 65 + mode.getValue(), check(feed, 0, 255, "feed")); }

    /** Version 1 helper. */
    public static byte[] getFullCutCommand() { return cut(POSCutMode.FULL); }

    /** Version 1 helper. */
    public static byte[] getPartialCutCommand() { return cut(POSCutMode.PARTIAL); }

    // --- Peripherals ------------------------------------------------------

    /** Pulse the cash drawer. Times are milliseconds (2 ms steps, max 510). */
    public static byte[] cashDrawer(POSDrawerPin pin, int onMs, int offMs) {
        return b(ESC, 'p', pin.getValue(), Math.min(255, Math.round(onMs / 2f)), Math.min(255, Math.round(offMs / 2f)));
    }

    /** Buzzer: beep {@code times} times for {@code duration} × 100 ms. */
    public static byte[] beep(int times, int duration) { return b(ESC, 'B', check(times, 1, 9, "times"), check(duration, 1, 9, "duration")); }

    // --- Barcodes ---------------------------------------------------------

    public static byte[] barcodeHeight(int dots) { return b(GS, 'h', check(dots, 1, 255, "height")); }
    public static byte[] barcodeWidth(int width) { return b(GS, 'w', check(width, 1, 6, "width")); }
    public static byte[] barcodeHriPosition(POSHriPosition position) { return b(GS, 'H', position.getValue()); }
    public static byte[] barcodeHriFont(POSFont font) { return b(GS, 'f', font.getValue()); }

    public static byte[] barcode(POSBarcodeType type, byte[] data) {
        if (data.length > 255) {
            throw new IllegalArgumentException("Barcode data must be at most 255 bytes");
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(b(GS, 'k', type.getValue(), data.length));
        out.writeBytes(data);
        return out.toByteArray();
    }

    /** GS ( k: 2D symbol function {@code fn} for symbol {@code cn}, followed by parameters. */
    public static byte[] symbol(int cn, int fn, byte[] params) {
        byte[] payload = new byte[params.length + 2];
        payload[0] = (byte) cn;
        payload[1] = (byte) fn;
        System.arraycopy(params, 0, payload, 2, params.length);
        return paren('k', payload);
    }

    public static byte[] symbol(int cn, int fn, int... params) {
        return symbol(cn, fn, b(params));
    }

    /** GS ( L: graphics command with the given payload. */
    public static byte[] graphics(byte[] payload) {
        return paren('L', payload);
    }

    // --- Page mode --------------------------------------------------------

    public static byte[] pageMode() { return b(ESC, 'L'); }
    public static byte[] standardMode() { return b(ESC, 'S'); }
    public static byte[] pageDirection(POSPageDirection direction) { return b(ESC, 'T', direction.getValue()); }

    public static byte[] pageArea(int x, int y, int width, int height) {
        return b(ESC, 'W', x & 0xFF, x >> 8, y & 0xFF, y >> 8, width & 0xFF, width >> 8, height & 0xFF, height >> 8);
    }

    public static byte[] pageVerticalPosition(int dots) { check(dots, 0, 0xFFFF, "position"); return b(GS, '$', dots & 0xFF, dots >> 8); }
    public static byte[] printPage() { return b(ESC, FF); }

    // --- Status -----------------------------------------------------------

    /** DLE EOT n: real-time status. 1 printer, 2 offline cause, 3 error cause, 4 paper sensor. */
    public static byte[] realtimeStatus(int n) { return b(DLE, 4, check(n, 1, 4, "status type")); }

    /** GS r n: transmit status. 1 paper sensor, 2 drawer. */
    public static byte[] transmitStatus(int n) { return b(GS, 'r', check(n, 1, 2, "status type")); }

    /** GS a n: automatic status back. */
    public static byte[] automaticStatusBack(int mask) { return b(GS, 'a', check(mask, 0, 255, "mask")); }

    /** DLE DC4 fn: real-time request (1 pulse drawer, 2 power off, 8 clear buffer). */
    public static byte[] realtimeRequest(int fn, int... args) {
        byte[] out = new byte[args.length + 3];
        out[0] = DLE;
        out[1] = 0x14;
        out[2] = (byte) fn;
        for (int i = 0; i < args.length; i++) {
            out[i + 3] = (byte) args[i];
        }
        return out;
    }
}
