package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** DataMatrix 2D code (ECC200). */
public final class POSDataMatrix extends POS2DCode {
    private final POSDataMatrixType type;
    private final int columns;
    private final int rows;
    private final int moduleSize;

    private POSDataMatrix(Builder b) {
        super(b.data, b.alignment);
        this.type = b.type;
        this.columns = POSCommand.check(b.columns, 0, 144, "columns");
        this.rows = POSCommand.check(b.rows, 0, 144, "rows");
        this.moduleSize = POSCommand.check(b.moduleSize, 2, 16, "module size");
    }

    @Override
    int cn() {
        return 54;
    }

    @Override
    void writeSetup(ByteArrayOutputStream out) {
        out.writeBytes(POSCommand.symbol(54, 66, type.getValue(), columns, rows));
        out.writeBytes(POSCommand.symbol(54, 67, moduleSize));
    }

    public static class Builder {
        private final byte[] data;
        private POSDataMatrixType type = POSDataMatrixType.SQUARE;
        private int columns;
        private int rows;
        private int moduleSize = 4;
        private POSTextAlignment alignment = POSTextAlignment.CENTER;

        public Builder(String data) { this.data = utf8(data); }
        public Builder(byte[] data) { this.data = data.clone(); }

        public Builder setType(POSDataMatrixType type) { this.type = type; return this; }
        /** Symbol size; 0 = automatic. */
        public Builder setSymbolSize(int columns, int rows) { this.columns = columns; this.rows = rows; return this; }
        public Builder setModuleSize(int dots) { this.moduleSize = dots; return this; }
        public Builder setAlignment(POSTextAlignment alignment) { this.alignment = alignment; return this; }

        public POSDataMatrix build() {
            return new POSDataMatrix(this);
        }
    }
}
