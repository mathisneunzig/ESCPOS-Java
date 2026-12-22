package de.neunziglabs.escpos;

/** Print direction in page mode (ESC T). */
public enum POSPageDirection {
    LEFT_TO_RIGHT(0),
    BOTTOM_TO_TOP(1),
    RIGHT_TO_LEFT(2),
    TOP_TO_BOTTOM(3);

    private final int value;

    POSPageDirection(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
