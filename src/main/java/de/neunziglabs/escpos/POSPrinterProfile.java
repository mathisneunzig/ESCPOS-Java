package de.neunziglabs.escpos;

/**
 * Describes a printer: paper width, characters per line for each font and
 * which features it supports. Used to wrap text, size columns, scale images
 * and skip commands the printer lacks.
 */
public record POSPrinterProfile(
    String name,
    int widthDots,
    int columnsFontA,
    int columnsFontB,
    int columnsFontC,
    POSCodePage codePage,
    boolean supportsCut,
    boolean supportsPartialCut,
    boolean supportsCashDrawer,
    boolean supportsBeep,
    boolean supports2DCodes,
    boolean supportsGraphics,
    boolean supportsColor,
    int cutFeedLines
) {
    public static final POSPrinterProfile GENERIC_58MM = new POSPrinterProfile("Generic 58mm", 384, 32, 42, 42, POSCodePage.PC437, true, false, true, false, true, false, false, 3);
    public static final POSPrinterProfile GENERIC_80MM = new POSPrinterProfile("Generic 80mm", 576, 48, 64, 64, POSCodePage.PC437, true, true, true, false, true, false, false, 3);
    public static final POSPrinterProfile EPSON_TM_T20 = new POSPrinterProfile("Epson TM-T20", 576, 48, 64, 64, POSCodePage.PC858, true, true, true, false, true, true, false, 3);
    public static final POSPrinterProfile EPSON_TM_T88 = new POSPrinterProfile("Epson TM-T88", 512, 42, 56, 56, POSCodePage.PC858, true, true, true, false, true, true, true, 3);
    public static final POSPrinterProfile EPSON_TM_M30 = new POSPrinterProfile("Epson TM-m30", 576, 48, 64, 64, POSCodePage.PC858, true, true, true, true, true, true, false, 3);
    public static final POSPrinterProfile EPSON_TM_U220 = new POSPrinterProfile("Epson TM-U220 (impact)", 200, 33, 40, 40, POSCodePage.PC437, true, true, true, false, false, false, true, 3);
    public static final POSPrinterProfile STAR_TSP100_ESCPOS = new POSPrinterProfile("Star TSP100 (ESC/POS mode)", 576, 48, 64, 64, POSCodePage.PC437, true, true, true, true, true, false, false, 3);
    public static final POSPrinterProfile BIXOLON_SRP350 = new POSPrinterProfile("Bixolon SRP-350", 512, 42, 56, 56, POSCodePage.PC437, true, true, true, false, true, false, false, 3);
    public static final POSPrinterProfile XPRINTER_58 = new POSPrinterProfile("Xprinter 58mm", 384, 32, 42, 42, POSCodePage.PC437, true, false, true, false, true, false, false, 3);
    public static final POSPrinterProfile XPRINTER_80 = new POSPrinterProfile("Xprinter 80mm", 576, 48, 64, 64, POSCodePage.PC437, true, true, true, false, true, false, false, 3);

    /** Characters per line for a font at a width multiplier. */
    public int columns(POSFont font, int widthMultiplier) {
        int base = switch (font) {
            case A -> columnsFontA;
            case B -> columnsFontB;
            default -> columnsFontC;
        };
        return Math.max(1, base / Math.max(1, widthMultiplier));
    }

    /** Characters per line for a style. */
    public int columns(POSStyle style) {
        return columns(style.font(), style.width());
    }

    public POSPrinterProfile withName(String v) { return new POSPrinterProfile(v, widthDots, columnsFontA, columnsFontB, columnsFontC, codePage, supportsCut, supportsPartialCut, supportsCashDrawer, supportsBeep, supports2DCodes, supportsGraphics, supportsColor, cutFeedLines); }
    public POSPrinterProfile withWidthDots(int v) { return new POSPrinterProfile(name, v, columnsFontA, columnsFontB, columnsFontC, codePage, supportsCut, supportsPartialCut, supportsCashDrawer, supportsBeep, supports2DCodes, supportsGraphics, supportsColor, cutFeedLines); }
    public POSPrinterProfile withColumns(int a, int b, int c) { return new POSPrinterProfile(name, widthDots, a, b, c, codePage, supportsCut, supportsPartialCut, supportsCashDrawer, supportsBeep, supports2DCodes, supportsGraphics, supportsColor, cutFeedLines); }
    public POSPrinterProfile withCodePage(POSCodePage v) { return new POSPrinterProfile(name, widthDots, columnsFontA, columnsFontB, columnsFontC, v, supportsCut, supportsPartialCut, supportsCashDrawer, supportsBeep, supports2DCodes, supportsGraphics, supportsColor, cutFeedLines); }
    public POSPrinterProfile withCut(boolean cut, boolean partial) { return new POSPrinterProfile(name, widthDots, columnsFontA, columnsFontB, columnsFontC, codePage, cut, partial, supportsCashDrawer, supportsBeep, supports2DCodes, supportsGraphics, supportsColor, cutFeedLines); }
    public POSPrinterProfile withCutFeedLines(int v) { return new POSPrinterProfile(name, widthDots, columnsFontA, columnsFontB, columnsFontC, codePage, supportsCut, supportsPartialCut, supportsCashDrawer, supportsBeep, supports2DCodes, supportsGraphics, supportsColor, v); }
}
