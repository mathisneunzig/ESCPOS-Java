package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** A 1D barcode with module width, height and human readable text (HRI). */
public final class POSBarcode implements POSComponent {
    private final String data;
    private final POSBarcodeType type;
    private final int width;
    private final int height;
    private final POSHriPosition hriPosition;
    private final POSFont hriFont;
    private final POSTextAlignment alignment;
    private final boolean validate;

    private POSBarcode(Builder b) {
        this.data = b.data;
        this.type = b.type;
        this.width = POSCommand.check(b.width, 1, 6, "barcode width");
        this.height = POSCommand.check(b.height, 1, 255, "barcode height");
        this.hriPosition = b.hriPosition;
        this.hriFont = b.hriFont;
        this.alignment = b.alignment;
        this.validate = b.validate;
        if (validate) {
            type.validate(data);
        }
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        String payload = data;
        if ((type == POSBarcodeType.CODE128 || type == POSBarcodeType.GS1_128) && !payload.startsWith("{")) {
            payload = "{B" + payload; // select code set B
        }
        out.writeBytes(POSCommand.align(alignment));
        out.writeBytes(POSCommand.barcodeWidth(width));
        out.writeBytes(POSCommand.barcodeHeight(height));
        out.writeBytes(POSCommand.barcodeHriPosition(hriPosition));
        out.writeBytes(POSCommand.barcodeHriFont(hriFont));
        out.writeBytes(POSCommand.barcode(type, payload.getBytes(StandardCharsets.ISO_8859_1)));
        out.write(POSCommand.LF);
        out.writeBytes(POSCommand.align(POSTextAlignment.LEFT));
    }

    public static class Builder {
        private final String data;
        private POSBarcodeType type = POSBarcodeType.CODE128;
        private int width = 3;
        private int height = 80;
        private POSHriPosition hriPosition = POSHriPosition.BELOW;
        private POSFont hriFont = POSFont.A;
        private POSTextAlignment alignment = POSTextAlignment.CENTER;
        private boolean validate = true;

        public Builder(String data) {
            this.data = data;
        }

        public Builder setType(POSBarcodeType type) { this.type = type; return this; }
        public Builder setWidth(int width) { this.width = width; return this; }
        public Builder setWidth(POSBarcodeWidth width) { this.width = width.getValue(); return this; }
        /** Height in dots (1-255). */
        public Builder setHeight(int height) { this.height = height; return this; }
        public Builder setHriPosition(POSHriPosition position) { this.hriPosition = position; return this; }
        public Builder setHriFont(POSFont font) { this.hriFont = font; return this; }
        public Builder setAlignment(POSTextAlignment alignment) { this.alignment = alignment; return this; }
        /** Turn off data validation, e.g. for printer-specific extensions. */
        public Builder setValidate(boolean validate) { this.validate = validate; return this; }

        public POSBarcode build() {
            return new POSBarcode(this);
        }
    }
}
