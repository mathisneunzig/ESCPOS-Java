package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Shared code of the GS ( k 2D symbols. */
abstract class POS2DCode implements POSComponent {
    protected final byte[] data;
    protected final POSTextAlignment alignment;

    POS2DCode(byte[] data, POSTextAlignment alignment) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("2D code data must not be empty");
        }
        this.data = data.clone();
        this.alignment = alignment;
    }

    static byte[] utf8(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    /** Symbol number (cn) of this code. */
    abstract int cn();

    /** Write the setup functions (size, error correction...). */
    abstract void writeSetup(ByteArrayOutputStream out);

    static byte[] storeParams(byte[] data) {
        byte[] params = new byte[data.length + 1];
        params[0] = 48;
        System.arraycopy(data, 0, params, 1, data.length);
        return params;
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        out.writeBytes(POSCommand.align(alignment));
        writeSetup(out);
        out.writeBytes(POSCommand.symbol(cn(), 80, storeParams(data)));
        out.writeBytes(POSCommand.symbol(cn(), 81, 48));
        out.write(POSCommand.LF);
        out.writeBytes(POSCommand.align(POSTextAlignment.LEFT));
    }
}
