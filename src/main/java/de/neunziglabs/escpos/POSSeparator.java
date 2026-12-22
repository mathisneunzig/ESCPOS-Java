package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** A full-width line made of a repeated character, e.g. "--------". */
public final class POSSeparator implements POSComponent {
    private final String pattern;
    private final POSStyle style;

    public POSSeparator() {
        this("-");
    }

    public POSSeparator(String pattern) {
        this(pattern, POSStyle.DEFAULT);
    }

    public POSSeparator(String pattern, POSStyle style) {
        if (pattern == null || pattern.isEmpty()) {
            throw new IllegalArgumentException("pattern must not be empty");
        }
        this.pattern = pattern;
        this.style = style;
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        int cols = ctx.profile().columns(style);
        String line = pattern.repeat(cols / pattern.length() + 1).substring(0, cols);
        new POSText(line, style).write(ctx, out);
    }
}
