package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** Opens the cash drawer connected to the printer. */
public final class POSCashDrawer implements POSComponent {
    private final POSDrawerPin pin;
    private final int onMs;
    private final int offMs;

    public POSCashDrawer() {
        this(POSDrawerPin.PIN_2, 100, 500);
    }

    public POSCashDrawer(POSDrawerPin pin, int onMs, int offMs) {
        this.pin = pin;
        this.onMs = onMs;
        this.offMs = offMs;
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        out.writeBytes(POSCommand.cashDrawer(pin, onMs, offMs));
    }
}
