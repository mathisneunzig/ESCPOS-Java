package de.neunziglabs.escpos.preset;

import de.neunziglabs.escpos.POSAztec;
import de.neunziglabs.escpos.POSBarcode;
import de.neunziglabs.escpos.POSBarcodeType;
import de.neunziglabs.escpos.POSDataMatrix;
import de.neunziglabs.escpos.POSDocument;
import de.neunziglabs.escpos.POSFont;
import de.neunziglabs.escpos.POSPDF417;
import de.neunziglabs.escpos.POSQRCode;
import de.neunziglabs.escpos.POSQRCodeErrorCorrection;
import de.neunziglabs.escpos.POSStyle;
import java.util.ArrayList;
import java.util.List;

/** Event ticket, voucher or coupon with a large scannable code. */
public class TicketPreset extends POSPreset<TicketPreset> {
    /** Symbology of the ticket code. */
    public enum CodeType { QR, BARCODE, PDF417, AZTEC, DATAMATRIX }

    private String title;
    private String subtitle;
    private String highlight;
    private final List<String[]> fields = new ArrayList<>();
    private String code;
    private CodeType codeType = CodeType.QR;
    private final List<String> terms = new ArrayList<>();

    public TicketPreset title(String title) {
        this.title = title;
        return this;
    }

    public TicketPreset title(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
        return this;
    }

    /** Large inverted text, e.g. a seat or "20% OFF". */
    public TicketPreset highlight(String text) {
        this.highlight = text;
        return this;
    }

    public TicketPreset field(String label, String value) {
        fields.add(new String[] {label, value});
        return this;
    }

    public TicketPreset code(String data) {
        return code(data, CodeType.QR);
    }

    public TicketPreset code(String data, CodeType type) {
        this.code = data;
        this.codeType = type;
        return this;
    }

    public TicketPreset terms(String... lines) {
        terms.addAll(List.of(lines));
        return this;
    }

    @Override
    public POSDocument build() {
        POSDocument doc = newDocument();
        if (title != null) {
            doc.heading(title);
        }
        if (subtitle != null) {
            doc.text(subtitle, POSStyle.DEFAULT.center());
        }
        doc.separator("=");
        if (highlight != null) {
            doc.text(" " + highlight + " ", POSStyle.DEFAULT.center().bold().size(2).invert()).feed();
        }
        for (String[] f : fields) {
            doc.keyValue(f[0], f[1]);
        }
        if (code != null) {
            doc.feed();
            switch (codeType) {
                case QR -> doc.qrCode(new POSQRCode.Builder(code).setSize(8).setErrorCorrection(POSQRCodeErrorCorrection.QUARTILE).build());
                case PDF417 -> doc.add(new POSPDF417.Builder(code).build());
                case AZTEC -> doc.add(new POSAztec.Builder(code).setModuleSize(6).build());
                case DATAMATRIX -> doc.add(new POSDataMatrix.Builder(code).setModuleSize(6).build());
                case BARCODE -> doc.barcode(new POSBarcode.Builder(code).setType(POSBarcodeType.CODE128).setHeight(100).build());
            }
            doc.text(code, POSStyle.DEFAULT.center().font(POSFont.B));
        }
        if (!terms.isEmpty()) {
            doc.separator();
            for (String t : terms) {
                doc.paragraph(t, POSStyle.DEFAULT.font(POSFont.B));
            }
        }
        return finish(doc);
    }
}
