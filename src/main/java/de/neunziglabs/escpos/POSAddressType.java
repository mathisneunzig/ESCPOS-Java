package de.neunziglabs.escpos;

import de.neunziglabs.escpos.preset.POSAddressFormat;

/** Address line order used by {@link POSAddress}. */
public enum POSAddressType {
    EU(POSAddressFormat.EU),
    UK(POSAddressFormat.UK),
    US(POSAddressFormat.US),
    JAPAN(POSAddressFormat.JAPAN);

    private final POSAddressFormat format;

    POSAddressType(POSAddressFormat format) {
        this.format = format;
    }

    public POSAddressFormat getFormat() {
        return format;
    }
}
