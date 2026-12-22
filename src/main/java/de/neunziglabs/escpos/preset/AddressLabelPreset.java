package de.neunziglabs.escpos.preset;

import de.neunziglabs.escpos.POSBarcode;
import de.neunziglabs.escpos.POSBarcodeType;
import de.neunziglabs.escpos.POSDocument;
import de.neunziglabs.escpos.POSFont;
import de.neunziglabs.escpos.POSStyle;
import de.neunziglabs.escpos.POSUnderline;
import java.util.ArrayList;
import java.util.List;

/** Shipping / address label with an optional sender line and tracking barcode. */
public class AddressLabelPreset extends POSPreset<AddressLabelPreset> {
    private POSAddressFormat format = POSAddressFormat.EU;
    private String sender;
    private Address recipient = Address.builder().build();
    private POSStyle style = POSStyle.DEFAULT;
    private String tracking;
    private final List<String> before = new ArrayList<>();
    private final List<String> after = new ArrayList<>();

    public AddressLabelPreset format(POSAddressFormat format) {
        this.format = format;
        return this;
    }

    /** Small return address at the top. */
    public AddressLabelPreset from(String senderLine) {
        this.sender = senderLine;
        return this;
    }

    public AddressLabelPreset to(Address recipient) {
        this.recipient = recipient;
        return this;
    }

    public AddressLabelPreset style(POSStyle style) {
        this.style = style;
        return this;
    }

    public AddressLabelPreset lineBefore(String line) {
        before.add(line);
        return this;
    }

    public AddressLabelPreset lineAfter(String line) {
        after.add(line);
        return this;
    }

    public AddressLabelPreset tracking(String code) {
        this.tracking = code;
        return this;
    }

    /** The address lines that will be printed. */
    public List<String> lines() {
        List<String> out = new ArrayList<>(before);
        out.addAll(format.lines(recipient));
        out.addAll(after);
        out.removeIf(l -> l == null || l.isBlank());
        return out;
    }

    @Override
    public POSDocument build() {
        POSDocument doc = newDocument();
        if (sender != null) {
            doc.text(sender, POSStyle.DEFAULT.font(POSFont.B).underline(POSUnderline.SINGLE)).feed();
        }
        for (String line : lines()) {
            doc.paragraph(line, style);
        }
        if (tracking != null) {
            doc.feed().barcode(new POSBarcode.Builder(tracking).setType(POSBarcodeType.CODE128).build());
        }
        return finish(doc);
    }
}
