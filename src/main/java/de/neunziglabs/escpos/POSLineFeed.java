package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** Feeds paper by a number of lines, or by dots. */
public final class POSLineFeed implements POSComponent {
    private final int amount;
    private final boolean dots;

    public POSLineFeed() {
        this(1);
    }

    public POSLineFeed(int lines) {
        this(lines, false);
    }

    public POSLineFeed(int amount, boolean dots) {
        this.amount = POSCommand.check(amount, 0, 255, dots ? "dots" : "lines");
        this.dots = dots;
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        if (dots) {
            out.writeBytes(POSCommand.feedDots(amount));
        } else if (amount == 1) {
            out.write(POSCommand.LF);
        } else {
            out.writeBytes(POSCommand.feedLines(amount));
        }
    }
}
