package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** MaxiCode 2D code, used for parcel sorting. */
public final class POSMaxiCode extends POS2DCode {
    private final POSMaxiCodeMode mode;

    public POSMaxiCode(String data) {
        this(data, POSMaxiCodeMode.MODE_2);
    }

    public POSMaxiCode(String data, POSMaxiCodeMode mode) {
        this(utf8(data), mode, POSTextAlignment.CENTER);
    }

    public POSMaxiCode(byte[] data, POSMaxiCodeMode mode, POSTextAlignment alignment) {
        super(data, alignment);
        this.mode = mode;
    }

    @Override
    int cn() {
        return 50;
    }

    @Override
    void writeSetup(ByteArrayOutputStream out) {
        out.writeBytes(POSCommand.symbol(50, 65, mode.getValue()));
    }
}
