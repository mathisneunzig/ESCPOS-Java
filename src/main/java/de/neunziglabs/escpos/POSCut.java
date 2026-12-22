package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/**
 * Feeds the paper past the cutter and cuts. Falls back to a full cut when
 * the profile has no partial cut, and to a plain feed without a cutter.
 */
public final class POSCut implements POSComponent {
    private final POSCutMode mode;
    private final int feedLines;

    public POSCut() {
        this(POSCutMode.FULL);
    }

    public POSCut(POSCutMode mode) {
        this(mode, -1);
    }

    /** @param feedLines lines to feed before cutting, -1 for the profile default */
    public POSCut(POSCutMode mode, int feedLines) {
        this.mode = mode;
        this.feedLines = feedLines;
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        int feed = feedLines < 0 ? ctx.profile().cutFeedLines() : feedLines;
        out.writeBytes(POSCommand.feedLines(feed));
        if (!ctx.profile().supportsCut()) {
            return;
        }
        POSCutMode m = mode == POSCutMode.PARTIAL && !ctx.profile().supportsPartialCut() ? POSCutMode.FULL : mode;
        out.writeBytes(POSCommand.cut(m));
    }
}
