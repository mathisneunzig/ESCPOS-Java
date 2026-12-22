package de.neunziglabs.escpos;

import static de.neunziglabs.escpos.TestBytes.contains;
import static de.neunziglabs.escpos.TestBytes.latin1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.neunziglabs.escpos.preset.Address;
import de.neunziglabs.escpos.preset.AddressLabelPreset;
import de.neunziglabs.escpos.preset.KitchenTicketPreset;
import de.neunziglabs.escpos.preset.ListPreset;
import de.neunziglabs.escpos.preset.POSAddressFormat;
import de.neunziglabs.escpos.preset.ReceiptPreset;
import de.neunziglabs.escpos.preset.ReportPreset;
import de.neunziglabs.escpos.preset.TicketPreset;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class PresetTest {

    private static BigDecimal bd(String v) {
        return new BigDecimal(v);
    }

    @Test
    void receiptTotals() {
        ReceiptPreset receipt = new ReceiptPreset(Locale.GERMANY, "EUR")
            .codePage(POSCodePage.PC858)
            .store("Café Mondo", "Hauptstraße 1", "69117 Heidelberg")
            .info("Receipt", "#1042")
            .item("Cappuccino", 2, 3.2, 19)
            .item("Croissant", 1, 2.5, 7)
            .discountPercent("Happy hour", 10)
            .payment("Cash", 20)
            .qrCode("https://example.com/r/1042")
            .footer("Thank you!");
        ReceiptPreset.Totals t = receipt.totals();
        assertEquals(bd("8.90"), t.subtotal());
        assertEquals(bd("8.01"), t.total());
        assertEquals(bd("11.99"), t.change());
        assertEquals(2, t.taxes().size());
        byte[] bytes = receipt.build().toBytes();
        String text = latin1(bytes);
        assertTrue(text.contains("TOTAL"));
        assertTrue(text.contains("Happy hour (10%)"));
        assertTrue(contains(bytes, 0xd5));
    }

    @Test
    void receiptSalesTaxOnTop() {
        assertEquals(bd("10.89"), new ReceiptPreset().item("A", 1, 10, 8.875).taxesOnTop().totals().total());
    }

    @Test
    void receiptColumnsStayAlignedWithFallbacks() {
        String text = latin1(new ReceiptPreset(Locale.GERMANY, "EUR").profile(POSPrinterProfile.GENERIC_58MM)
            .item("Cappuccino", 2, 3.2).build().toBytes());
        assertTrue(text.contains("2x    Cappuccino        6,40 EUR"));
    }

    @Test
    void listStyles() {
        String text = latin1(new ListPreset(ListPreset.Style.CHECKBOX).profile(POSPrinterProfile.GENERIC_58MM)
            .title("Groceries").section("Fruit").item("Apples", "6").checkedItem("Bananas").section("Dairy")
            .item("Milk", false, 1, null).build().toBytes());
        assertTrue(text.contains("[ ] Apples"));
        assertTrue(text.contains("[x] Bananas"));
        assertTrue(text.contains("  [ ] Milk"));
        String numbered = latin1(new ListPreset(ListPreset.Style.NUMBERED).items("a", "b").build().toBytes());
        assertTrue(numbered.contains("1. a") && numbered.contains("2. b"));
    }

    @Test
    void otherPresets() {
        String kitchen = latin1(new KitchenTicketPreset().order("17").table("5").item(2, "Burger", "no onions").build().toBytes());
        assertTrue(kitchen.contains("#17") && kitchen.contains("2 x Burger") && kitchen.contains("+ no onions"));
        String ticket = latin1(new TicketPreset().title("Concert").field("Seat", "A12").code("TICKET-1").build().toBytes());
        assertTrue(ticket.contains("Seat") && ticket.contains("TICKET-1"));
        String report = latin1(new ReportPreset().title("Z-Report").section("Sales").row("Gross", "100.00").build().toBytes());
        assertTrue(report.contains("Gross ...") && report.contains("SALES"));
    }

    @Test
    void addressFormats() {
        Address us = Address.builder().name("Jane Doe").houseNumber("1").street("Main St").city("Springfield").region("IL").postalCode("62701").build();
        assertEquals(List.of("Jane Doe", "1 Main St", "Springfield, IL  62701"), POSAddressFormat.US.lines(us));
        Address eu = Address.builder().name("Max Muster").street("Europaplatz").houseNumber("17").postalCode("69115").city("Heidelberg").build();
        assertEquals(List.of("Max Muster", "Europaplatz 17", "69115 Heidelberg"), new AddressLabelPreset().to(eu).lines());
        Address jp = Address.builder().name("山田太郎").postalCode("100-0001").prefecture("東京都").city("千代田区").locality("千代田").houseNumber("1-1").build();
        assertEquals(List.of("〒100-0001", "東京都 千代田区", "千代田 1-1", "山田太郎 様"), POSAddressFormat.JAPAN.lines(jp));
    }

    @Test
    void legacyAddressBuilder() {
        POSAddress.Builder b = new POSAddress.Builder().setType(POSAddressType.EU).setRecipientName("Mathis Neunzig")
            .setStreet("Europaplatz").setHouseNumber("17").setCity("Heidelberg").setPostalCode("69115");
        assertEquals(List.of("Mathis Neunzig", "Europaplatz 17", "69115 Heidelberg"), b.lines());
        assertTrue(latin1(b.build().toBytes()).contains("69115 Heidelberg"));
    }
}
