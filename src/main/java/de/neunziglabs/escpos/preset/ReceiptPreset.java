package de.neunziglabs.escpos.preset;

import de.neunziglabs.escpos.POSBarcode;
import de.neunziglabs.escpos.POSBarcodeType;
import de.neunziglabs.escpos.POSDocument;
import de.neunziglabs.escpos.POSEncoder;
import de.neunziglabs.escpos.POSFont;
import de.neunziglabs.escpos.POSImage;
import de.neunziglabs.escpos.POSQRCode;
import de.neunziglabs.escpos.POSStyle;
import de.neunziglabs.escpos.POSTable;
import de.neunziglabs.escpos.POSTable.Column;
import de.neunziglabs.escpos.POSTextAlignment;
import de.neunziglabs.escpos.image.POSBitmap;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * A sales receipt: store header, line items, discounts, charges, taxes,
 * total, payments, change and a footer with an optional QR code or barcode.
 *
 * <pre>{@code
 * POSDocument receipt = new ReceiptPreset(Locale.GERMANY, "EUR")
 *     .store("Café Mondo", "Hauptstraße 1", "69117 Heidelberg")
 *     .item("Cappuccino", 2, 3.20, 19)
 *     .payment("Cash", 10)
 *     .build();
 * }</pre>
 *
 * Taxes are computed from each item's rate and shown as included in the
 * prices (EU style); call {@link #taxesOnTop()} for US-style sales tax.
 */
public class ReceiptPreset extends POSPreset<ReceiptPreset> {
    /** A line item. {@code taxRate} is a percentage or null. */
    public record Item(String name, BigDecimal quantity, BigDecimal unitPrice, BigDecimal taxRate, BigDecimal discount, String note) {
        public BigDecimal total() {
            return quantity.multiply(unitPrice).subtract(discount).setScale(2, RoundingMode.HALF_UP);
        }
    }

    /** A labelled amount (discount, charge, tax, payment). */
    public record Line(String label, BigDecimal amount) {
    }

    /** Everything computed from the items, discounts, charges and payments. */
    public record Totals(BigDecimal subtotal, List<Line> discounts, List<Line> charges, List<Line> taxes, BigDecimal taxTotal,
                         BigDecimal total, BigDecimal paid, BigDecimal change, BigDecimal due) {
    }

    private record Discount(String label, BigDecimal amount, boolean percent) {
    }

    private final NumberFormat format;
    private String storeName;
    private final List<String> storeLines = new ArrayList<>();
    private POSBitmap logo;
    private final List<String[]> info = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private final List<Discount> discounts = new ArrayList<>();
    private final List<Line> charges = new ArrayList<>();
    private final List<Line> payments = new ArrayList<>();
    private List<Line> manualTaxes;
    private boolean taxesIncluded = true;
    private final List<String> footer = new ArrayList<>();
    private String qrData;
    private POSBarcode barcode;

    /** Amounts as plain numbers with two decimals. */
    public ReceiptPreset() {
        this(Locale.US, null);
    }

    /** Amounts formatted as {@code currencyCode} (e.g. "EUR") for {@code locale}. */
    public ReceiptPreset(Locale locale, String currencyCode) {
        if (currencyCode == null) {
            format = NumberFormat.getNumberInstance(locale);
        } else {
            format = NumberFormat.getCurrencyInstance(locale);
            format.setCurrency(Currency.getInstance(currencyCode));
        }
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
    }

    public String money(BigDecimal amount) {
        return format.format(amount).replace('\u00a0', ' ').replace('\u202f', ' ');
    }

    public ReceiptPreset store(String name, String... lines) {
        this.storeName = name;
        this.storeLines.addAll(List.of(lines));
        return this;
    }

    public ReceiptPreset logo(POSBitmap logo) {
        this.logo = logo;
        return this;
    }

    /** A label/value line under the header, e.g. ("Receipt", "#1042"). */
    public ReceiptPreset info(String label, String value) {
        info.add(new String[] {label, value});
        return this;
    }

    public ReceiptPreset item(String name, double quantity, double unitPrice) {
        return item(name, BigDecimal.valueOf(quantity), BigDecimal.valueOf(unitPrice), null, BigDecimal.ZERO, null);
    }

    public ReceiptPreset item(String name, double quantity, double unitPrice, double taxRate) {
        return item(name, BigDecimal.valueOf(quantity), BigDecimal.valueOf(unitPrice), BigDecimal.valueOf(taxRate), BigDecimal.ZERO, null);
    }

    public ReceiptPreset item(String name, BigDecimal quantity, BigDecimal unitPrice, BigDecimal taxRate, BigDecimal discount, String note) {
        items.add(new Item(name, quantity, unitPrice, taxRate, discount == null ? BigDecimal.ZERO : discount, note));
        return this;
    }

    public ReceiptPreset discount(String label, double amount) {
        discounts.add(new Discount(label, BigDecimal.valueOf(amount), false));
        return this;
    }

    public ReceiptPreset discountPercent(String label, double percent) {
        discounts.add(new Discount(label, BigDecimal.valueOf(percent), true));
        return this;
    }

    /** Extra charge such as a tip, delivery or service fee. */
    public ReceiptPreset charge(String label, double amount) {
        charges.add(new Line(label, BigDecimal.valueOf(amount)));
        return this;
    }

    /** Add taxes to the total instead of showing them as included. */
    public ReceiptPreset taxesOnTop() {
        taxesIncluded = false;
        return this;
    }

    /** Set the tax lines yourself instead of computing them. */
    public ReceiptPreset taxes(List<Line> lines) {
        manualTaxes = List.copyOf(lines);
        return this;
    }

    public ReceiptPreset payment(String method, double amount) {
        payments.add(new Line(method, BigDecimal.valueOf(amount)));
        return this;
    }

    public ReceiptPreset footer(String... lines) {
        footer.addAll(List.of(lines));
        return this;
    }

    public ReceiptPreset qrCode(String data) {
        qrData = data;
        barcode = null;
        return this;
    }

    public ReceiptPreset barcode(String data) {
        barcode = new POSBarcode.Builder(data).setType(POSBarcodeType.CODE128).build();
        qrData = null;
        return this;
    }

    private static BigDecimal r(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    private static String pct(BigDecimal p) {
        return p.stripTrailingZeros().toPlainString() + "%";
    }

    public Totals totals() {
        BigDecimal subtotal = r(items.stream().map(Item::total).reduce(BigDecimal.ZERO, BigDecimal::add));
        List<Line> discountLines = new ArrayList<>();
        BigDecimal discountTotal = BigDecimal.ZERO;
        for (Discount d : discounts) {
            BigDecimal amount = r(d.percent() ? subtotal.multiply(d.amount()).divide(BigDecimal.valueOf(100)) : d.amount());
            discountTotal = discountTotal.add(amount);
            discountLines.add(new Line(d.percent() ? d.label() + " (" + pct(d.amount()) + ")" : d.label(), amount));
        }
        BigDecimal factor = subtotal.signum() == 0 ? BigDecimal.ONE
            : subtotal.subtract(discountTotal).divide(subtotal, 10, RoundingMode.HALF_UP);
        List<Line> taxLines = manualTaxes;
        if (taxLines == null) {
            Map<BigDecimal, BigDecimal> byRate = new TreeMap<>();
            for (Item i : items) {
                if (i.taxRate() != null) {
                    byRate.merge(i.taxRate().stripTrailingZeros(), i.total().multiply(factor), BigDecimal::add);
                }
            }
            taxLines = new ArrayList<>();
            for (Map.Entry<BigDecimal, BigDecimal> e : byRate.entrySet()) {
                BigDecimal rate = e.getKey().divide(BigDecimal.valueOf(100));
                BigDecimal base = e.getValue();
                BigDecimal tax = taxesIncluded
                    ? base.subtract(base.divide(BigDecimal.ONE.add(rate), 10, RoundingMode.HALF_UP))
                    : base.multiply(rate);
                taxLines.add(new Line((taxesIncluded ? "incl. " : "") + "Tax " + pct(e.getKey()), r(tax)));
            }
        }
        BigDecimal taxTotal = r(taxLines.stream().map(Line::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
        BigDecimal chargeTotal = r(charges.stream().map(Line::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
        BigDecimal total = r(subtotal.subtract(discountTotal).add(chargeTotal).add(taxesIncluded ? BigDecimal.ZERO : taxTotal));
        BigDecimal paid = r(payments.stream().map(Line::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
        BigDecimal change = paid.subtract(total).max(BigDecimal.ZERO);
        BigDecimal due = total.subtract(paid).max(BigDecimal.ZERO);
        return new Totals(subtotal, discountLines, List.copyOf(charges), taxLines, taxTotal, total, paid, r(change), r(due));
    }

    @Override
    public POSDocument build() {
        POSDocument doc = newDocument();
        Totals t = totals();
        if (logo != null) {
            doc.image(new POSImage.Builder(logo).setWidth(Math.min(logo.getWidth(), Math.min(300, getProfile().widthDots()))).build());
        }
        if (storeName != null) {
            doc.heading(storeName);
            for (String line : storeLines) {
                doc.text(line, POSStyle.DEFAULT.center());
            }
            doc.feed();
        }
        for (String[] i : info) {
            doc.keyValue(i[0], i[1]);
        }
        if (!info.isEmpty()) {
            doc.separator();
        }

        int qtyWidth = 5;
        int priceWidth = 9;
        for (Item i : items) {
            priceWidth = Math.max(priceWidth, POSEncoder.width(money(i.total())));
        }
        String indent = " ".repeat(qtyWidth + 1);
        for (Item i : items) {
            String qty = i.quantity().stripTrailingZeros().toPlainString() + "x";
            doc.table(new POSTable(Column.fixed(qtyWidth), Column.flex(), Column.fixed(priceWidth, POSTextAlignment.RIGHT))
                .addRow(qty, i.name(), money(i.total())));
            if (i.quantity().compareTo(BigDecimal.ONE) != 0) {
                doc.text(indent + "@ " + money(i.unitPrice()));
            }
            if (i.discount().signum() != 0) {
                doc.text(indent + "Discount -" + money(i.discount()));
            }
            if (i.note() != null) {
                doc.paragraph(indent + i.note());
            }
        }
        doc.separator();
        doc.keyValue("Subtotal", money(t.subtotal()));
        for (Line d : t.discounts()) {
            doc.keyValue(d.label(), "-" + money(d.amount()));
        }
        for (Line c : t.charges()) {
            doc.keyValue(c.label(), money(c.amount()));
        }
        if (!taxesIncluded) {
            for (Line tax : t.taxes()) {
                doc.keyValue(tax.label(), money(tax.amount()));
            }
        }
        doc.separator("=");
        doc.keyValue("TOTAL", money(t.total()), POSStyle.DEFAULT.bold().size(1, 2));
        if (taxesIncluded) {
            for (Line tax : t.taxes()) {
                doc.keyValue(tax.label(), money(tax.amount()), POSStyle.DEFAULT.font(POSFont.B));
            }
        }
        if (!payments.isEmpty()) {
            doc.feed();
            for (Line p : payments) {
                doc.keyValue(p.label(), money(p.amount()));
            }
            if (t.change().signum() > 0) {
                doc.keyValue("Change", money(t.change()), POSStyle.DEFAULT.bold());
            }
            if (t.due().signum() > 0) {
                doc.keyValue("Amount due", money(t.due()), POSStyle.DEFAULT.bold());
            }
        }
        if (qrData != null || barcode != null || !footer.isEmpty()) {
            doc.feed();
        }
        if (qrData != null) {
            doc.qrCode(new POSQRCode.Builder(qrData).build());
        }
        if (barcode != null) {
            doc.barcode(barcode);
        }
        for (String line : footer) {
            doc.paragraph(line, POSStyle.DEFAULT.center());
        }
        return finish(doc);
    }
}
