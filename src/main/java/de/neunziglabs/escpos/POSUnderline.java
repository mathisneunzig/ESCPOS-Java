package de.neunziglabs.escpos;

/** Underline thickness (ESC -). */
public enum POSUnderline {
    NONE(0),
    SINGLE(1),
    DOUBLE(2);

    private final int value;

    POSUnderline(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
