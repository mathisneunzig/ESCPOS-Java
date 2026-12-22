package de.neunziglabs.escpos;

/** Aztec code mode. */
public enum POSAztecMode {
    FULL_RANGE(0),
    COMPACT(1);

    private final int value;

    POSAztecMode(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
