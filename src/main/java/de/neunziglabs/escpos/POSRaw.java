package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** Bytes sent to the printer unchanged. */
public final class POSRaw implements POSComponent {
    private final byte[] bytes;

    public POSRaw(byte[] bytes) {
        this.bytes = bytes.clone();
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        out.writeBytes(bytes);
    }
}
