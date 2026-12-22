package de.neunziglabs.escpos;

/** Character font (ESC M). Most printers have A and B; some have C. */
public enum POSFont {
    A(0),
    B(1),
    C(2),
    D(3),
    E(4);

    private final int value;

    POSFont(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
