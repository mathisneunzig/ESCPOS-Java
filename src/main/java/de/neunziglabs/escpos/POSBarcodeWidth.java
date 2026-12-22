package de.neunziglabs.escpos;

/** Barcode module widths from version 1. Any width from 1 to 6 can also be passed as a number. */
public enum POSBarcodeWidth {
    THINNEST(2),
    THIN(3),
    DEFAULT(4),
    THICK(5),
    THICKEST(6);

    private final int value;

    POSBarcodeWidth(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
