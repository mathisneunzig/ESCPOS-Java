package de.neunziglabs.escpos;

/** MaxiCode mode. */
public enum POSMaxiCodeMode {
    MODE_2(50),
    MODE_3(51),
    MODE_4(52),
    MODE_5(53),
    MODE_6(54);

    private final int value;

    POSMaxiCodeMode(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
