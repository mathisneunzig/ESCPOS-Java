package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** A line with a label on the left and a value on the right, e.g. "Total ....... 9.99". */
public final class POSKeyValue implements POSComponent {
    private final String key;
    private final String value;
    private final POSStyle style;
    private final String fill;

    public POSKeyValue(String key, String value) {
        this(key, value, POSStyle.DEFAULT, " ");
    }

    public POSKeyValue(String key, String value, POSStyle style) {
        this(key, value, style, " ");
    }

    public POSKeyValue(String key, String value, POSStyle style, String fill) {
        this.key = key;
        this.value = value;
        this.style = style.align(POSTextAlignment.LEFT);
        this.fill = fill == null || fill.isEmpty() ? " " : fill;
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        int cols = ctx.profile().columns(style);
        String k = ctx.encoder().normalize(POSSpecialCharacter.expand(key));
        String v = ctx.encoder().normalize(POSSpecialCharacter.expand(value));
        int space = cols - POSEncoder.width(k) - POSEncoder.width(v);
        if (space < 1) {
            new POSText(k, style, true, true).write(ctx, out);
            new POSText(v, style.right()).write(ctx, out);
            return;
        }
        String filler = space > 2 && !fill.equals(" ")
            ? " " + fill.repeat(space).substring(0, space - 2) + " "
            : " ".repeat(space);
        new POSText(k + filler + v, style).write(ctx, out);
    }
}
