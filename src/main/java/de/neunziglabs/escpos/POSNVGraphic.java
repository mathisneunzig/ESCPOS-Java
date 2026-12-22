package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** Prints a graphic stored in the printer's non-volatile memory, identified by a two-character key. */
public final class POSNVGraphic implements POSComponent {
    private final String key;
    private final int scaleX;
    private final int scaleY;
    private final POSTextAlignment alignment;

    public POSNVGraphic(String key) {
        this(key, 1, 1, POSTextAlignment.CENTER);
    }

    public POSNVGraphic(String key, int scaleX, int scaleY, POSTextAlignment alignment) {
        if (key == null || key.length() != 2) {
            throw new IllegalArgumentException("NV graphic key must be two characters");
        }
        this.key = key;
        this.scaleX = POSCommand.check(scaleX, 1, 2, "scaleX");
        this.scaleY = POSCommand.check(scaleY, 1, 2, "scaleY");
        this.alignment = alignment;
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        out.writeBytes(POSCommand.align(alignment));
        out.writeBytes(POSCommand.graphics(new byte[] {48, 69, (byte) key.charAt(0), (byte) key.charAt(1), (byte) scaleX, (byte) scaleY}));
        out.writeBytes(POSCommand.align(POSTextAlignment.LEFT));
    }
}
