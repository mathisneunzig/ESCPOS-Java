package de.neunziglabs.escpos;

/** Paper cut mode (GS V). */
public enum POSCutMode {
    FULL(0),
    PARTIAL(1);

    private final int value;

    POSCutMode(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
