package de.neunziglabs.escpos;

import static de.neunziglabs.escpos.TestBytes.contains;
import static de.neunziglabs.escpos.TestBytes.latin1;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Code written against version 1 must keep compiling and printing. */
class LegacyApiTest {

    @Test
    void receiptBuilder() {
        POSReceipt receipt = new POSReceipt.Builder()
            .setTitle("Test Receipt")
            .addComponent(new POSText.Builder("Item: ABC").setStyle(POSPrintStyle.BOLD).setAlignment(POSTextAlignment.RIGHT).build())
            .addComponent(new POSBarcode.Builder("123456789012").setType(POSBarcodeType.JAN13_EAN13).setWidth(POSBarcodeWidth.THIN).build())
            .addComponent(new POSQRCode.Builder("https://example.com").setSize(POSQRCodeSize.LARGE).setErrorCorrection(POSQRCodeErrorCorrection.HIGH).build())
            .addItem("Product 1", 10.0)
            .setFooter("Thank You!")
            .build();
        String text = latin1(receipt.toBytes());
        assertTrue(text.indexOf("Test Receipt") < text.indexOf("Item: ABC"));
        assertTrue(text.contains("Product 1                 10.00"));
        assertTrue(text.contains("Thank You!"));
        assertTrue(contains(receipt.toBytes(), 0x1d, 0x77, 3));
    }

    @Test
    void specialCharacters() {
        assertTrue(latin1(new POSText.Builder("Total: {EUR} 99.99").build().toBytes()).contains("Total: EUR 99.99"));
        assertTrue(latin1(new POSText.Builder("Total: {CAD} 99.99").build().toBytes()).contains("Total: C$ 99.99"));
    }

    @Test
    void cutCommands() {
        assertTrue(contains(POSCommand.getFullCutCommand(), 0x1d, 0x56, 0));
        assertTrue(contains(POSCommand.getPartialCutCommand(), 0x1d, 0x56, 1));
    }
}
