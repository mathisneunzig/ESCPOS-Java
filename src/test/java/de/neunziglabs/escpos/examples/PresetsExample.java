package de.neunziglabs.escpos.examples;

import de.neunziglabs.escpos.POSBarcodeType;
import de.neunziglabs.escpos.POSCodePage;
import de.neunziglabs.escpos.POSDocument;
import de.neunziglabs.escpos.POSFont;
import de.neunziglabs.escpos.POSPrinter;
import de.neunziglabs.escpos.POSPrinterProfile;
import de.neunziglabs.escpos.POSStyle;
import de.neunziglabs.escpos.POSTable;
import de.neunziglabs.escpos.POSTable.Column;
import de.neunziglabs.escpos.POSTextAlignment;
import de.neunziglabs.escpos.POSUnderline;
import de.neunziglabs.escpos.preset.Address;
import de.neunziglabs.escpos.preset.AddressLabelPreset;
import de.neunziglabs.escpos.preset.KitchenTicketPreset;
import de.neunziglabs.escpos.preset.ListPreset;
import de.neunziglabs.escpos.preset.ReceiptPreset;
import de.neunziglabs.escpos.preset.ReportPreset;
import de.neunziglabs.escpos.preset.TicketPreset;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Prints every preset. Without arguments the jobs are written to .bin files;
 * pass a printer name or an IP address to print them.
 */
public final class PresetsExample {
    private PresetsExample() {
    }

    public static Map<String, POSDocument> documents() {
        POSPrinterProfile profile = POSPrinterProfile.GENERIC_80MM;
        Map<String, POSDocument> docs = new LinkedHashMap<>();

        docs.put("receipt", new ReceiptPreset(Locale.GERMANY, "EUR").profile(profile).codePage(POSCodePage.PC858)
            .store("Café Mondo", "Hauptstraße 1", "69117 Heidelberg", "+49 6221 123456")
            .info("Receipt", "#1042")
            .info("Cashier", "Anna")
            .item("Cappuccino", 2, 3.20, 19)
            .item("Croissant", 1, 2.50, 7)
            .item("Mineral water 0.5l", 1, 2.90, 19)
            .discountPercent("Loyalty card", 10)
            .payment("Card", 10.60)
            .qrCode("https://example.com/receipt/1042")
            .footer("Thank you for your visit!", "Please come again.")
            .build());

        docs.put("list", new ListPreset(ListPreset.Style.CHECKBOX).profile(profile)
            .title("Shopping list").date()
            .section("Fruit & veg").item("Apples", "6").item("Tomatoes", true, 0, "500 g")
            .section("Dairy").item("Milk", "2 l").item("Cheese").subItem("Gouda")
            .footer("Don't forget the bags!")
            .build());

        docs.put("kitchen", new KitchenTicketPreset().profile(profile)
            .order("17").type("Dine in").table("5").server("Max").time(LocalTime.now())
            .item(2, "Cheeseburger", List.of("no onions", "extra cheese"), null, "Mains")
            .item(1, "Caesar salad", List.of(), "allergy: nuts", "Mains")
            .item(3, "Brownie", List.of(), null, "Dessert")
            .build());

        docs.put("ticket", new TicketPreset().profile(profile)
            .title("Summer Open Air", "Heidelberg Castle")
            .highlight("ROW 4 - SEAT 12")
            .field("Date", "12.07.2027, 19:30").field("Admission", "18:30").field("Price", "49,00 €")
            .code("TKT-2027-000123")
            .terms("Non-refundable. Valid for one person.")
            .build());

        docs.put("report", new ReportPreset().profile(profile)
            .title("Z-Report").info("Register", "1")
            .section("Sales").row("Gross sales", "1.234,50").row("Refunds", "-12,00").boldRow("Net sales", "1.222,50")
            .section("Payments")
            .table(new POSTable(Column.flex(), Column.fixed(6, POSTextAlignment.RIGHT), Column.fixed(10, POSTextAlignment.RIGHT))
                .header("Method", "Count", "Amount").headerSeparator("-")
                .addRow("Cash", "41", "512,30").addRow("Card", "58", "710,20"))
            .build());

        docs.put("label", new AddressLabelPreset().profile(profile)
            .from("Mathis Neunzig - Europaplatz 17 - 69115 Heidelberg")
            .to(Address.builder().name("Erika Mustermann").street("Heidestraße").houseNumber("17")
                .postalCode("51147").city("Köln").country("GERMANY").build())
            .style(POSStyle.DEFAULT.size(2))
            .tracking("JJD000390007")
            .build());

        docs.put("features", new POSDocument(profile, POSCodePage.PC858)
            .heading("Feature tour")
            .text("Bold", POSStyle.DEFAULT.bold())
            .text("Double underline", POSStyle.DEFAULT.underline(POSUnderline.DOUBLE))
            .text("Inverted", POSStyle.DEFAULT.invert())
            .text("Font B", POSStyle.DEFAULT.font(POSFont.B))
            .text("Upside down", POSStyle.DEFAULT.upsideDown())
            .text("Size 2", POSStyle.DEFAULT.size(2))
            .text("Right", POSStyle.DEFAULT.right())
            .inline("Mixed ", POSStyle.DEFAULT).inline("styles ", POSStyle.DEFAULT.bold()).text("in one line", POSStyle.DEFAULT.underlined())
            .paragraph("This paragraph is long enough to wrap automatically at the edge of the paper, word by word.")
            .separator("=")
            .barcode("4006381333931", POSBarcodeType.EAN13)
            .qrCode("https://github.com/mathisneunzig/ESCPOS-Java")
            .pdf417("PDF417 example")
            .dataMatrix("DataMatrix example")
            .cut());
        return docs;
    }

    public static void main(String[] args) throws IOException {
        Map<String, POSDocument> docs = documents();
        if (args.length == 0) {
            for (Map.Entry<String, POSDocument> e : docs.entrySet()) {
                Files.write(Path.of(e.getKey() + ".bin"), e.getValue().toBytes());
            }
            System.out.println("Wrote " + docs.size() + " files");
            return;
        }
        String target = args[0];
        try (POSPrinter printer = target.matches("\\d+\\.\\d+\\.\\d+\\.\\d+") ? POSPrinter.network(target) : POSPrinter.byName(target)) {
            docs.values().forEach(printer::print);
        }
    }
}
