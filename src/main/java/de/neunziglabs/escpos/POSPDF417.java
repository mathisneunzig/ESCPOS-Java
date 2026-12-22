package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** PDF417 stacked barcode. */
public final class POSPDF417 extends POS2DCode {
    private final int columns;
    private final int rows;
    private final int moduleWidth;
    private final int rowHeight;
    private final int errorCorrectionLevel;
    private final boolean truncated;

    private POSPDF417(Builder b) {
        super(b.data, b.alignment);
        this.columns = POSCommand.check(b.columns, 0, 30, "columns");
        this.rows = b.rows == 0 ? 0 : POSCommand.check(b.rows, 3, 90, "rows");
        this.moduleWidth = POSCommand.check(b.moduleWidth, 2, 8, "module width");
        this.rowHeight = POSCommand.check(b.rowHeight, 2, 8, "row height");
        this.errorCorrectionLevel = POSCommand.check(b.errorCorrectionLevel, 0, 8, "error correction level");
        this.truncated = b.truncated;
    }

    @Override
    int cn() {
        return 48;
    }

    @Override
    void writeSetup(ByteArrayOutputStream out) {
        out.writeBytes(POSCommand.symbol(48, 65, columns));
        out.writeBytes(POSCommand.symbol(48, 66, rows));
        out.writeBytes(POSCommand.symbol(48, 67, moduleWidth));
        out.writeBytes(POSCommand.symbol(48, 68, rowHeight));
        out.writeBytes(POSCommand.symbol(48, 69, 48, 48 + errorCorrectionLevel));
        out.writeBytes(POSCommand.symbol(48, 70, truncated ? 1 : 0));
    }

    public static class Builder {
        private final byte[] data;
        private int columns;
        private int rows;
        private int moduleWidth = 3;
        private int rowHeight = 3;
        private int errorCorrectionLevel = 1;
        private boolean truncated;
        private POSTextAlignment alignment = POSTextAlignment.CENTER;

        public Builder(String data) { this.data = utf8(data); }
        public Builder(byte[] data) { this.data = data.clone(); }

        /** Data columns (1-30), 0 = automatic. */
        public Builder setColumns(int columns) { this.columns = columns; return this; }
        /** Rows (3-90), 0 = automatic. */
        public Builder setRows(int rows) { this.rows = rows; return this; }
        public Builder setModuleWidth(int dots) { this.moduleWidth = dots; return this; }
        public Builder setRowHeight(int multiple) { this.rowHeight = multiple; return this; }
        /** Error correction level 0-8. */
        public Builder setErrorCorrectionLevel(int level) { this.errorCorrectionLevel = level; return this; }
        public Builder setTruncated(boolean truncated) { this.truncated = truncated; return this; }
        public Builder setAlignment(POSTextAlignment alignment) { this.alignment = alignment; return this; }

        public POSPDF417 build() {
            return new POSPDF417(this);
        }
    }
}
