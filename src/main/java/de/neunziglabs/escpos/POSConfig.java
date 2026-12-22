package de.neunziglabs.escpos;

/** Global switch to stop real printing, e.g. while running tests. */
public final class POSConfig {
    private static volatile boolean disablePrinting;

    private POSConfig() {
    }

    public static boolean isPrintingDisabled() {
        return disablePrinting;
    }

    public static void setDisablePrinting(boolean disable) {
        disablePrinting = disable;
    }
}
