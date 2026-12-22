package de.neunziglabs.escpos;

/** Text alignment (ESC a). */
public enum POSTextAlignment {
    LEFT(0),
    CENTER(1),
    RIGHT(2);

    private final int value;

    POSTextAlignment(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
