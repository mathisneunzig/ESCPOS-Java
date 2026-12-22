package de.neunziglabs.escpos;

/** QR module sizes from version 1. Any size from 1 to 16 can also be passed as a number. */
public enum POSQRCodeSize {
    SMALL(2),
    MEDIUM(3),
    LARGE(4),
    EXTRA_LARGE(5);

    private final int value;

    POSQRCodeSize(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
