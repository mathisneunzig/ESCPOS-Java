package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** Aztec 2D code. */
public final class POSAztec extends POS2DCode {
    private final POSAztecMode mode;
    private final int layers;
    private final int moduleSize;
    private final int errorCorrectionPercent;

    private POSAztec(Builder b) {
        super(b.data, b.alignment);
        this.mode = b.mode;
        this.layers = POSCommand.check(b.layers, 0, 32, "layers");
        this.moduleSize = POSCommand.check(b.moduleSize, 2, 16, "module size");
        this.errorCorrectionPercent = POSCommand.check(b.errorCorrectionPercent, 5, 95, "error correction");
    }

    @Override
    int cn() {
        return 53;
    }

    @Override
    void writeSetup(ByteArrayOutputStream out) {
        out.writeBytes(POSCommand.symbol(53, 66, mode.getValue(), layers));
        out.writeBytes(POSCommand.symbol(53, 67, moduleSize));
        out.writeBytes(POSCommand.symbol(53, 69, errorCorrectionPercent));
    }

    public static class Builder {
        private final byte[] data;
        private POSAztecMode mode = POSAztecMode.FULL_RANGE;
        private int layers;
        private int moduleSize = 4;
        private int errorCorrectionPercent = 23;
        private POSTextAlignment alignment = POSTextAlignment.CENTER;

        public Builder(String data) { this.data = utf8(data); }
        public Builder(byte[] data) { this.data = data.clone(); }

        public Builder setMode(POSAztecMode mode) { this.mode = mode; return this; }
        /** Data layers; 0 = automatic. */
        public Builder setLayers(int layers) { this.layers = layers; return this; }
        public Builder setModuleSize(int dots) { this.moduleSize = dots; return this; }
        public Builder setErrorCorrection(int percent) { this.errorCorrectionPercent = percent; return this; }
        public Builder setAlignment(POSTextAlignment alignment) { this.alignment = alignment; return this; }

        public POSAztec build() {
            return new POSAztec(this);
        }
    }
}
