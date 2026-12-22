package de.neunziglabs.escpos;

/** QR code model. */
public enum POSQRModel {
    MODEL_1(49),
    MODEL_2(50),
    MICRO(51);

    private final int value;

    POSQRModel(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
