package de.neunziglabs.escpos;

import de.neunziglabs.escpos.image.POSBitmap;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * An ordered list of components that becomes one print job. The methods
 * return the document, so calls can be chained:
 *
 * <pre>{@code
 * new POSDocument(POSPrinterProfile.GENERIC_80MM)
 *     .heading("Hello")
 *     .text("Bold and centred", POSStyle.DEFAULT.bold().center())
 *     .qrCode("https://example.com")
 *     .cut();
 * }</pre>
 */
public class POSDocument implements POSComponent {
    private final List<POSComponent> components = new ArrayList<>();
    private POSPrinterProfile profile;
    private POSCodePage codePage;
    private POSCharacterSet characterSet;
    private boolean initialize = true;

    public POSDocument() {
        this(POSPrinterProfile.GENERIC_80MM);
    }

    public POSDocument(POSPrinterProfile profile) {
        this.profile = Objects.requireNonNull(profile, "profile");
        this.codePage = profile.codePage();
    }

    public POSDocument(POSPrinterProfile profile, POSCodePage codePage) {
        this(profile);
        this.codePage = Objects.requireNonNull(codePage, "codePage");
    }

    // --- Settings -----------------------------------------------------------

    public POSPrinterProfile getProfile() { return profile; }

    public POSDocument setProfile(POSPrinterProfile profile) {
        this.profile = Objects.requireNonNull(profile, "profile");
        return this;
    }

    public POSCodePage getCodePage() { return codePage; }

    public POSDocument setCodePage(POSCodePage codePage) {
        this.codePage = Objects.requireNonNull(codePage, "codePage");
        return this;
    }

    public POSDocument setCharacterSet(POSCharacterSet characterSet) {
        this.characterSet = characterSet;
        return this;
    }

    /** Whether the job starts with ESC @ (reset). Default true. */
    public POSDocument setInitialize(boolean initialize) {
        this.initialize = initialize;
        return this;
    }

    public List<POSComponent> getComponents() {
        return Collections.unmodifiableList(components);
    }

    // --- Generic --------------------------------------------------------------

    public POSDocument add(POSComponent... items) {
        for (POSComponent c : items) {
            components.add(Objects.requireNonNull(c, "component"));
        }
        return this;
    }

    /** Version 1 name for {@link #add}. */
    public void addComponent(POSComponent component) {
        add(component);
    }

    /** Version 1: insert at a position. */
    public void addComponent(POSComponent component, int index) {
        components.add(index, Objects.requireNonNull(component, "component"));
    }

    public POSDocument raw(byte[] bytes) {
        return add(new POSRaw(bytes));
    }

    // --- Text -----------------------------------------------------------------

    public POSDocument text(String text) {
        return add(new POSText(text));
    }

    public POSDocument text(String text, POSStyle style) {
        return add(new POSText(text, style));
    }

    /** Text without a line break, to combine styles on one line. */
    public POSDocument inline(String text, POSStyle style) {
        return add(new POSText(text, style, false, false));
    }

    /** Text that wraps at the paper width. */
    public POSDocument paragraph(String text) {
        return paragraph(text, POSStyle.DEFAULT);
    }

    public POSDocument paragraph(String text, POSStyle style) {
        return add(new POSText(text, style, true, true));
    }

    /** Large, bold, centred title. */
    public POSDocument heading(String text) {
        return add(new POSText(text, POSStyle.DEFAULT.bold().center().size(2), true, true));
    }

    /** Bold, centred, double height subtitle. */
    public POSDocument subheading(String text) {
        return add(new POSText(text, POSStyle.DEFAULT.bold().center().size(1, 2), true, true));
    }

    public POSDocument separator() {
        return add(new POSSeparator());
    }

    public POSDocument separator(String pattern) {
        return add(new POSSeparator(pattern));
    }

    public POSDocument keyValue(String key, String value) {
        return add(new POSKeyValue(key, value));
    }

    public POSDocument keyValue(String key, String value, POSStyle style) {
        return add(new POSKeyValue(key, value, style));
    }

    public POSDocument table(POSTable table) {
        return add(table);
    }

    // --- Paper / peripherals --------------------------------------------------

    public POSDocument feed() {
        return add(new POSLineFeed(1));
    }

    public POSDocument feed(int lines) {
        return add(new POSLineFeed(lines));
    }

    public POSDocument feedDots(int dots) {
        return add(new POSLineFeed(dots, true));
    }

    /** Version 1 name for {@link #feed()}. */
    public void addLineFeed() {
        feed();
    }

    /** Version 1 name for {@link #feed(int)}. */
    public void addLineFeed(int count) {
        feed(count);
    }

    public POSDocument cut() {
        return add(new POSCut(POSCutMode.FULL));
    }

    public POSDocument partialCut() {
        return add(new POSCut(POSCutMode.PARTIAL));
    }

    public POSDocument cut(POSCutMode mode, int feedLines) {
        return add(new POSCut(mode, feedLines));
    }

    public POSDocument openCashDrawer() {
        return add(new POSCashDrawer());
    }

    public POSDocument openCashDrawer(POSDrawerPin pin, int onMs, int offMs) {
        return add(new POSCashDrawer(pin, onMs, offMs));
    }

    public POSDocument beep(int times, int duration) {
        return add(new POSBeep(times, duration));
    }

    // --- Codes and images -------------------------------------------------------

    public POSDocument barcode(String data, POSBarcodeType type) {
        return add(new POSBarcode.Builder(data).setType(type).build());
    }

    public POSDocument barcode(POSBarcode barcode) {
        return add(barcode);
    }

    public POSDocument qrCode(String data) {
        return add(new POSQRCode.Builder(data).build());
    }

    public POSDocument qrCode(POSQRCode qr) {
        return add(qr);
    }

    public POSDocument pdf417(String data) {
        return add(new POSPDF417.Builder(data).build());
    }

    public POSDocument dataMatrix(String data) {
        return add(new POSDataMatrix.Builder(data).build());
    }

    public POSDocument aztec(String data) {
        return add(new POSAztec.Builder(data).build());
    }

    public POSDocument maxiCode(String data) {
        return add(new POSMaxiCode(data));
    }

    public POSDocument image(POSBitmap bitmap) {
        return add(new POSImage.Builder(bitmap).build());
    }

    public POSDocument image(POSImage image) {
        return add(image);
    }

    public POSDocument nvGraphic(String key) {
        return add(new POSNVGraphic(key));
    }

    /** Lay out content in page mode: {@code doc.page(new POSPageMode(300), p -> p.text("A", 0, 30))}. */
    public POSDocument page(POSPageMode page, Consumer<POSPageMode> build) {
        build.accept(page);
        return add(page);
    }

    // --- Output -------------------------------------------------------------------

    public POSContext context() {
        return POSContext.of(profile, codePage);
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        if (initialize) {
            out.writeBytes(POSCommand.initialize());
        }
        if (characterSet != null) {
            out.writeBytes(POSCommand.characterSet(characterSet));
        }
        out.writeBytes(ctx.encoder().getCodePage().selectCommand());
        for (POSComponent c : components) {
            c.write(ctx, out);
        }
    }

    /** The complete print job. */
    @Override
    public byte[] toBytes() {
        return toBytes(context());
    }

    /** Hex dump of the job, e.g. for debugging or snapshot tests. */
    public String toHex() {
        return HexFormat.ofDelimiter(" ").formatHex(toBytes());
    }
}
