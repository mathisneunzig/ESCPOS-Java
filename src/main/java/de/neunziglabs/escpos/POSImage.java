package de.neunziglabs.escpos;

import de.neunziglabs.escpos.image.POSBitmap;
import de.neunziglabs.escpos.image.POSDithering;
import de.neunziglabs.escpos.image.POSImageMode;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;

/** A raster image, scaled to the paper width by default and dithered to black and white. */
public final class POSImage implements POSComponent {
    private final POSBitmap bitmap;
    private final int width;
    private final int height;
    private final POSDithering dithering;
    private final int threshold;
    private final POSImageMode mode;
    private final POSTextAlignment alignment;
    private final boolean fitToPaper;
    private final int bandHeight;

    private POSImage(Builder b) {
        this.bitmap = b.bitmap;
        this.width = b.width;
        this.height = b.height;
        this.dithering = b.dithering;
        this.threshold = b.threshold;
        this.mode = b.mode;
        this.alignment = b.alignment;
        this.fitToPaper = b.fitToPaper;
        this.bandHeight = b.bandHeight;
    }

    /** The scaled bitmap that will be printed for a profile. */
    public POSBitmap prepare(POSPrinterProfile profile) {
        POSBitmap bmp = bitmap.resize(width, height);
        if (fitToPaper && bmp.getWidth() > profile.widthDots()) {
            bmp = bmp.resize(profile.widthDots(), 0);
        }
        return bmp;
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        POSBitmap bmp = prepare(ctx.profile());
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        boolean[] mono = bmp.toMonochrome(dithering, threshold);
        out.writeBytes(POSCommand.align(alignment));
        if (mode == POSImageMode.COLUMN) {
            out.writeBytes(POSCommand.lineSpacing(24));
            for (int top = 0; top < h; top += 24) {
                out.writeBytes(new byte[] {POSCommand.ESC, '*', 33, (byte) (w & 0xFF), (byte) (w >> 8)});
                byte[] band = new byte[w * 3];
                for (int x = 0; x < w; x++) {
                    for (int k = 0; k < 24; k++) {
                        int y = top + k;
                        if (y < h && mono[y * w + x]) {
                            band[x * 3 + (k >> 3)] |= (byte) (0x80 >> (k & 7));
                        }
                    }
                }
                out.writeBytes(band);
                out.write(POSCommand.LF);
            }
            out.writeBytes(POSCommand.defaultLineSpacing());
        } else {
            int bytesPerRow = (w + 7) / 8;
            for (int top = 0; top < h; top += bandHeight) {
                int rows = Math.min(bandHeight, h - top);
                byte[] band = new byte[bytesPerRow * rows];
                for (int y = 0; y < rows; y++) {
                    for (int x = 0; x < w; x++) {
                        if (mono[(top + y) * w + x]) {
                            band[y * bytesPerRow + (x >> 3)] |= (byte) (0x80 >> (x & 7));
                        }
                    }
                }
                if (mode == POSImageMode.GRAPHICS) {
                    byte[] payload = new byte[band.length + 10];
                    byte[] header = {48, 112, 48, 1, 1, 49, (byte) (w & 0xFF), (byte) (w >> 8), (byte) (rows & 0xFF), (byte) (rows >> 8)};
                    System.arraycopy(header, 0, payload, 0, 10);
                    System.arraycopy(band, 0, payload, 10, band.length);
                    out.writeBytes(POSCommand.graphics(payload));
                    out.writeBytes(POSCommand.graphics(new byte[] {48, 50}));
                } else {
                    out.writeBytes(new byte[] {POSCommand.GS, 'v', '0', 0, (byte) (bytesPerRow & 0xFF), (byte) (bytesPerRow >> 8),
                        (byte) (rows & 0xFF), (byte) (rows >> 8)});
                    out.writeBytes(band);
                }
            }
        }
        out.writeBytes(POSCommand.align(POSTextAlignment.LEFT));
    }

    public static class Builder {
        private final POSBitmap bitmap;
        private int width;
        private int height;
        private POSDithering dithering = POSDithering.FLOYD_STEINBERG;
        private int threshold = 128;
        private POSImageMode mode = POSImageMode.RASTER;
        private POSTextAlignment alignment = POSTextAlignment.CENTER;
        private boolean fitToPaper = true;
        private int bandHeight = 128;

        public Builder(POSBitmap bitmap) { this.bitmap = bitmap; }
        public Builder(BufferedImage image) { this(POSBitmap.fromImage(image)); }
        public Builder(File file) { this(POSBitmap.fromFile(file)); }

        /** Target size in dots; leave one at 0 to keep the aspect ratio. */
        public Builder setSize(int width, int height) { this.width = width; this.height = height; return this; }
        public Builder setWidth(int width) { this.width = width; return this; }
        public Builder setDithering(POSDithering dithering) { this.dithering = dithering; return this; }
        public Builder setThreshold(int threshold) { this.threshold = threshold; return this; }
        public Builder setMode(POSImageMode mode) { this.mode = mode; return this; }
        public Builder setAlignment(POSTextAlignment alignment) { this.alignment = alignment; return this; }
        public Builder setFitToPaper(boolean fit) { this.fitToPaper = fit; return this; }
        /** Rows sent per command; lower it if your printer has a small buffer. */
        public Builder setBandHeight(int rows) { this.bandHeight = POSCommand.check(rows, 1, 2047, "band height"); return this; }

        public POSImage build() {
            return new POSImage(this);
        }
    }
}
