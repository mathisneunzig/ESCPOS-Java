package de.neunziglabs.escpos;

/** Print mode flags (ESC !) from version 1. New code should use {@link POSStyle}. */
public enum POSPrintStyle {
    NONE(0),
    FONT_B(1),
    BOLD(8),
    DOUBLE_HEIGHT(16),
    DOUBLE_WIDTH(32),
    UNDERLINE(128);

    private final int value;

    POSPrintStyle(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
