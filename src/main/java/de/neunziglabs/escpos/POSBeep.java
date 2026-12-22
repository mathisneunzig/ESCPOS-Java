package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;

/** Sounds the printer's buzzer. */
public final class POSBeep implements POSComponent {
    private final int times;
    private final int duration;

    public POSBeep() {
        this(1, 1);
    }

    /** @param duration length of each beep in units of 100 ms (1-9) */
    public POSBeep(int times, int duration) {
        this.times = POSCommand.check(times, 1, 9, "times");
        this.duration = POSCommand.check(duration, 1, 9, "duration");
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        out.writeBytes(POSCommand.beep(times, duration));
    }
}
