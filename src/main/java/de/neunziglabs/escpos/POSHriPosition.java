package de.neunziglabs.escpos;

/** Where the human readable text of a barcode is printed (GS H). */
public enum POSHriPosition {
    NONE(0),
    ABOVE(1),
    BELOW(2),
    BOTH(3);

    private final int value;

    POSHriPosition(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
