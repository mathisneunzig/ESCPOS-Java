package de.neunziglabs.escpos.image;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.function.IntBinaryOperator;
import javax.imageio.ImageIO;

/**
 * A grayscale image held in memory: one luminance value per pixel from
 * 0 (black) to 255 (white). Transparent pixels become white.
 */
public final class POSBitmap {
    private final int width;
    private final int height;
    private final int[] gray;

    public POSBitmap(int width, int height, int[] gray) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Bitmap must have a positive size");
        }
        if (gray.length != width * height) {
            throw new IllegalArgumentException("Expected " + width * height + " pixels, got " + gray.length);
        }
        this.width = width;
        this.height = height;
        this.gray = gray;
    }

    public static POSBitmap fromImage(BufferedImage image) {
        int w = image.getWidth();
        int h = image.getHeight();
        int[] gray = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = image.getRGB(x, y);
                double a = ((argb >>> 24) & 0xFF) / 255.0;
                double lum = 0.299 * ((argb >> 16) & 0xFF) + 0.587 * ((argb >> 8) & 0xFF) + 0.114 * (argb & 0xFF);
                gray[y * w + x] = (int) Math.round(lum * a + 255 * (1 - a));
            }
        }
        return new POSBitmap(w, h, gray);
    }

    /** Read any format ImageIO supports (PNG, JPEG, GIF, BMP). */
    public static POSBitmap fromFile(File file) {
        try {
            BufferedImage img = ImageIO.read(file);
            if (img == null) {
                throw new IllegalArgumentException("Unsupported image format: " + file);
            }
            return fromImage(img);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static POSBitmap fromStream(InputStream in) {
        try {
            BufferedImage img = ImageIO.read(in);
            if (img == null) {
                throw new IllegalArgumentException("Unsupported image format");
            }
            return fromImage(img);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Build a bitmap from a function {@code (x, y) -> gray}. */
    public static POSBitmap fromFunction(int width, int height, IntBinaryOperator fn) {
        int[] gray = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                gray[y * width + x] = fn.applyAsInt(x, y);
            }
        }
        return new POSBitmap(width, height, gray);
    }

    public int getWidth() { return width; }

    public int getHeight() { return height; }

    public int getGray(int x, int y) { return gray[y * width + x]; }

    /** Bilinear resize; pass 0 for one dimension to keep the aspect ratio. */
    public POSBitmap resize(int newWidth, int newHeight) {
        if (newWidth <= 0 && newHeight <= 0) {
            return this;
        }
        int w = newWidth > 0 ? newWidth : Math.max(1, Math.round((float) width * newHeight / height));
        int h = newHeight > 0 ? newHeight : Math.max(1, Math.round((float) height * w / width));
        BufferedImage src = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        for (int i = 0; i < gray.length; i++) {
            int g = Math.max(0, Math.min(255, gray[i]));
            src.getRaster().setSample(i % width, i / width, 0, g);
        }
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        int[] out = new int[w * h];
        dst.getRaster().getSamples(0, 0, w, h, 0, out);
        return new POSBitmap(w, h, out);
    }

    /** Convert to 1-bit: {@code true} = black. */
    public boolean[] toMonochrome(POSDithering dithering, int threshold) {
        boolean[] out = new boolean[width * height];
        switch (dithering) {
            case THRESHOLD -> {
                for (int i = 0; i < out.length; i++) {
                    out[i] = gray[i] < threshold;
                }
            }
            case ORDERED -> {
                int[] m = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        double t = (m[(y % 4) * 4 + (x % 4)] + 0.5) / 16 * 255;
                        out[y * width + x] = gray[y * width + x] < t;
                    }
                }
            }
            case FLOYD_STEINBERG -> diffuse(out, threshold, 16, new int[][] {{1, 0, 7}, {-1, 1, 3}, {0, 1, 5}, {1, 1, 1}});
            case ATKINSON -> diffuse(out, threshold, 8, new int[][] {{1, 0, 1}, {2, 0, 1}, {-1, 1, 1}, {0, 1, 1}, {1, 1, 1}, {0, 2, 1}});
        }
        return out;
    }

    private void diffuse(boolean[] out, int threshold, int divisor, int[][] kernel) {
        double[] buf = new double[gray.length];
        for (int i = 0; i < gray.length; i++) {
            buf[i] = gray[i];
        }
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                boolean black = buf[i] < threshold;
                out[i] = black;
                double err = buf[i] - (black ? 0 : 255);
                for (int[] k : kernel) {
                    int nx = x + k[0];
                    int ny = y + k[1];
                    if (nx >= 0 && nx < width && ny < height) {
                        buf[ny * width + nx] += err * k[2] / divisor;
                    }
                }
            }
        }
    }
}
