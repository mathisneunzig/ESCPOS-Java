package de.neunziglabs.escpos;

import java.util.regex.Pattern;

/** 1D barcode symbologies (GS k, format B) with the data each one accepts. */
public enum POSBarcodeType {
    UPC_A(65, "\\d{11,12}", "11 or 12 digits"),
    UPC_E(66, "\\d{6,8}|\\d{11,12}", "6-8 or 11-12 digits"),
    EAN13(67, "\\d{12,13}", "12 or 13 digits"),
    EAN8(68, "\\d{7,8}", "7 or 8 digits"),
    CODE39(69, "\\*?[0-9A-Z $%+\\-./]+\\*?", "digits, A-Z, space and $%+-./"),
    ITF(70, "(\\d\\d)+", "an even number of digits"),
    CODABAR(71, "[A-Da-d][0-9$+\\-./:]+[A-Da-d]", "start/stop A-D around 0-9$+-./:"),
    CODE93(72, "[\\x00-\\x7f]+", "ASCII characters"),
    CODE128(73, "[\\x00-\\x7f]+", "ASCII characters"),
    GS1_128(74, "[\\x00-\\x7f]+", "ASCII characters"),
    GS1_DATABAR_OMNIDIRECTIONAL(75, "\\d{13,14}", "13 or 14 digits"),
    GS1_DATABAR_TRUNCATED(76, "\\d{13,14}", "13 or 14 digits"),
    GS1_DATABAR_LIMITED(77, "[01]\\d{12,13}", "13 or 14 digits starting with 0 or 1"),
    GS1_DATABAR_EXPANDED(78, "[\\x00-\\x7f]+", "ASCII characters"),
    CODE128_AUTO(79, "[\\x00-\\xff]+", "Latin-1 characters"),

    /** Version 1 name of {@link #EAN13}. */
    JAN13_EAN13(67, "\\d{12,13}", "12 or 13 digits"),
    /** Version 1 name of {@link #EAN8}. */
    JAN8_EAN8(68, "\\d{7,8}", "7 or 8 digits"),
    /** Version 1 name of {@link #CODABAR}. */
    CODABAR_NW_7(71, "[A-Da-d][0-9$+\\-./:]+[A-Da-d]", "start/stop A-D around 0-9$+-./:");

    private final int value;
    private final Pattern pattern;
    private final String description;

    POSBarcodeType(int value, String regex, String description) {
        this.value = value;
        this.pattern = Pattern.compile(regex);
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    /** True if the printer can encode {@code data} with this symbology. */
    public boolean accepts(String data) {
        return data != null && pattern.matcher(data).matches();
    }

    /** Throws {@link IllegalArgumentException} with a readable message for invalid data. */
    public void validate(String data) {
        if (!accepts(data)) {
            throw new IllegalArgumentException("Invalid data \"" + data + "\" for " + name() + ": expected " + description);
        }
    }
}
