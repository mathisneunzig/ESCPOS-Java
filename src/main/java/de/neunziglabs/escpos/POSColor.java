package de.neunziglabs.escpos;

/** Print colour on two-colour printers (ESC r). */
public enum POSColor {
    BLACK(0),
    RED(1);

    private final int value;

    POSColor(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
