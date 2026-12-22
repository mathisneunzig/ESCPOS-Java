package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** Anything that can be part of a print job. */
public interface POSComponent {
    /** Append this component's bytes to {@code out}. */
    void write(POSContext ctx, ByteArrayOutputStream out);

    default byte[] toBytes(POSContext ctx) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        write(ctx, out);
        return out.toByteArray();
    }

    /** Bytes of this component alone, for an 80 mm printer. */
    default byte[] toBytes() {
        return toBytes(POSContext.defaults());
    }
}
