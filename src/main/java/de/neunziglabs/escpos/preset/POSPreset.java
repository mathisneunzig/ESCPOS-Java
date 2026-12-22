package de.neunziglabs.escpos.preset;

import de.neunziglabs.escpos.POSCodePage;
import de.neunziglabs.escpos.POSCutMode;
import de.neunziglabs.escpos.POSDocument;
import de.neunziglabs.escpos.POSPrinterProfile;

/**
 * Base class of the ready-made layouts. Configure the preset, then call
 * {@link #build()} to get a normal {@link POSDocument} that can be extended
 * or printed.
 *
 * @param <T> the concrete preset type, for chaining
 */
public abstract class POSPreset<T extends POSPreset<T>> {
    private POSPrinterProfile profile = POSPrinterProfile.GENERIC_80MM;
    private POSCodePage codePage;
    private boolean cut = true;
    private POSCutMode cutMode = POSCutMode.PARTIAL;
    private boolean openDrawer;
    /** Number of beeps at the end; 0 for none. */
    protected int beepTimes;

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T profile(POSPrinterProfile profile) {
        this.profile = profile;
        return self();
    }

    public T codePage(POSCodePage codePage) {
        this.codePage = codePage;
        return self();
    }

    /** Cut at the end (default: partial cut). */
    public T cut(boolean enabled) {
        this.cut = enabled;
        return self();
    }

    public T cut(POSCutMode mode) {
        this.cut = true;
        this.cutMode = mode;
        return self();
    }

    public T openCashDrawer(boolean enabled) {
        this.openDrawer = enabled;
        return self();
    }

    public T beep(int times) {
        this.beepTimes = times;
        return self();
    }

    protected POSDocument newDocument() {
        return codePage == null ? new POSDocument(profile) : new POSDocument(profile, codePage);
    }

    protected POSPrinterProfile getProfile() {
        return profile;
    }

    protected POSDocument finish(POSDocument doc) {
        if (beepTimes > 0) {
            doc.beep(beepTimes, 1);
        }
        if (cut) {
            doc.cut(cutMode, -1);
        } else {
            doc.feed(3);
        }
        if (openDrawer) {
            doc.openCashDrawer();
        }
        return doc;
    }

    public abstract POSDocument build();
}
