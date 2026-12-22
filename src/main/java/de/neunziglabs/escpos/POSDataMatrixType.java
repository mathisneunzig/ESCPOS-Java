package de.neunziglabs.escpos;

/** DataMatrix symbol shape. */
public enum POSDataMatrixType {
    SQUARE(0),
    RECTANGLE(1);

    private final int value;

    POSDataMatrixType(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
