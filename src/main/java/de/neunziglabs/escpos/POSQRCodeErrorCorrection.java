package de.neunziglabs.escpos;

/** QR code error correction level. */
public enum POSQRCodeErrorCorrection {
    LOW(48),
    MEDIUM(49),
    QUARTILE(50),
    HIGH(51);

    private final int value;

    POSQRCodeErrorCorrection(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
