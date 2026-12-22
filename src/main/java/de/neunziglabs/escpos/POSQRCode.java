package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** QR code (model 1, model 2 or micro QR). Data is encoded as UTF-8 unless given as bytes. */
public final class POSQRCode extends POS2DCode {
    private final int moduleSize;
    private final POSQRCodeErrorCorrection errorCorrection;
    private final POSQRModel model;

    private POSQRCode(Builder b) {
        super(b.data, b.alignment);
        if (b.data.length > 7089) {
            throw new IllegalArgumentException("QR code data too long (max 7089 bytes)");
        }
        this.moduleSize = POSCommand.check(b.moduleSize, 1, 16, "QR module size");
        this.errorCorrection = b.errorCorrection;
        this.model = b.model;
    }

    @Override
    int cn() {
        return 49;
    }

    @Override
    void writeSetup(ByteArrayOutputStream out) {
        out.writeBytes(POSCommand.symbol(49, 65, model.getValue(), 0));
        out.writeBytes(POSCommand.symbol(49, 67, moduleSize));
        out.writeBytes(POSCommand.symbol(49, 69, errorCorrection.getValue()));
    }

    public static class Builder {
        private final byte[] data;
        private int moduleSize = 6;
        private POSQRCodeErrorCorrection errorCorrection = POSQRCodeErrorCorrection.MEDIUM;
        private POSQRModel model = POSQRModel.MODEL_2;
        private POSTextAlignment alignment = POSTextAlignment.CENTER;

        public Builder(String data) { this.data = utf8(data); }
        public Builder(byte[] data) { this.data = data.clone(); }

        /** Module size in dots (1-16). */
        public Builder setSize(int moduleSize) { this.moduleSize = moduleSize; return this; }
        public Builder setSize(POSQRCodeSize size) { this.moduleSize = size.getValue(); return this; }
        public Builder setErrorCorrection(POSQRCodeErrorCorrection ec) { this.errorCorrection = ec; return this; }
        public Builder setModel(POSQRModel model) { this.model = model; return this; }
        public Builder setAlignment(POSTextAlignment alignment) { this.alignment = alignment; return this; }

        public POSQRCode build() {
            return new POSQRCode(this);
        }
    }
}
