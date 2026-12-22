package de.neunziglabs.escpos;

/** Information components need while encoding: the printer profile and the text encoder. */
public record POSContext(POSPrinterProfile profile, POSEncoder encoder) {
    public static POSContext of(POSPrinterProfile profile) {
        return new POSContext(profile, new POSEncoder(profile.codePage()));
    }

    public static POSContext of(POSPrinterProfile profile, POSCodePage codePage) {
        return new POSContext(profile, new POSEncoder(codePage));
    }

    /** 80 mm printer with code page PC437. */
    public static POSContext defaults() {
        return of(POSPrinterProfile.GENERIC_80MM);
    }
}
