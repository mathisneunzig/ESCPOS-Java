package de.neunziglabs.escpos;

/** Cash drawer connector pin (ESC p). */
public enum POSDrawerPin {
    PIN_2(0),
    PIN_5(1);

    private final int value;

    POSDrawerPin(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
