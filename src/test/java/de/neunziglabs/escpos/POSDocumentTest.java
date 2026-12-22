package de.neunziglabs.escpos;

import static de.neunziglabs.escpos.TestBytes.contains;
import static de.neunziglabs.escpos.TestBytes.latin1;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.neunziglabs.escpos.POSTable.Column;
import de.neunziglabs.escpos.image.POSBitmap;
import de.neunziglabs.escpos.image.POSDithering;
import de.neunziglabs.escpos.image.POSImageMode;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

class POSDocumentTest {

    @Test
    void startsWithInitializeAndCodePage() {
        byte[] bytes = new POSDocument(POSPrinterProfile.GENERIC_80MM, POSCodePage.PC858).toBytes();
        assertArrayEquals(new byte[] {0x1b, 0x40, 0x1b, 0x74, 19}, bytes);
    }

    @Test
    void multiByteCodePageUsesKanjiMode() {
        byte[] bytes = new POSDocument(POSPrinterProfile.GENERIC_80MM, POSCodePage.GB18030).text("你好").toBytes();
        assertTrue(contains(bytes, 0x1c, 0x26));
        assertTrue(contains(bytes, 0xc4, 0xe3, 0xba, 0xc3));
    }

    @Test
    void textStylesAreSetAndReset() {
        POSStyle style = POSStyle.DEFAULT.bold().underline(POSUnderline.DOUBLE).size(3).center().invert();
        byte[] bytes = new POSDocument().text("Hi", style).toBytes();
        assertTrue(contains(bytes, 0x1b, 0x61, 1));
        assertTrue(contains(bytes, 0x1b, 0x45, 1));
        assertTrue(contains(bytes, 0x1b, 0x2d, 2));
        assertTrue(contains(bytes, 0x1d, 0x21, 0x22));
        assertTrue(contains(bytes, 0x1d, 0x42, 1));
        assertTrue(contains(bytes, 'H', 'i', 0x0a));
        assertTrue(contains(bytes, 0x1b, 0x45, 0));
        assertTrue(contains(bytes, 0x1d, 0x21, 0));
    }

    @Test
    void encoderUsesCodePageAndFallbacks() {
        assertArrayEquals(new byte[] {(byte) 0xd5}, new POSEncoder(POSCodePage.PC858).encode("€"));
        assertArrayEquals(new byte[] {(byte) 0x80, (byte) 0xe4}, new POSEncoder(POSCodePage.WPC1252).encode("€ä"));
        assertEquals("EUR", latin1(new POSEncoder(POSCodePage.PC437).encode("€")));
        assertArrayEquals(new byte[] {(byte) 0x84}, new POSEncoder(POSCodePage.PC437).encode("ä"));
        assertEquals("l", latin1(new POSEncoder(POSCodePage.PC437).encode("ł")));
        assertEquals("?", latin1(new POSEncoder(POSCodePage.PC437).encode("漢")));
    }

    @Test
    void placeholdersExpand() {
        byte[] bytes = new POSDocument(POSPrinterProfile.GENERIC_80MM, POSCodePage.PC858).text("{EUR} 5 {CAD}").toBytes();
        assertTrue(contains(bytes, 0xd5, ' ', '5', ' ', 'C', '$'));
        assertEquals("Total: {UNKNOWN}", POSSpecialCharacter.expand("Total: {UNKNOWN}"));
    }

    @Test
    void wrapAndFit() {
        assertEquals(List.of("hello world", "foo"), POSTextLayout.wrap("hello world foo", 11));
        assertEquals(List.of("abcd", "efgh", "ij"), POSTextLayout.wrap("abcdefghij", 4));
        assertEquals("  ab", POSTextLayout.fit("ab", 4, POSTextAlignment.RIGHT));
        assertEquals(4, POSEncoder.width("漢字"));
    }

    @Test
    void tableUsesFullWidth() {
        POSTable table = new POSTable(Column.fixed(4), Column.flex(), Column.fixed(6, POSTextAlignment.RIGHT));
        List<String> lines = table.renderRow(List.of("2x", "Coffee", "6.40"), 32, s -> s);
        assertEquals(32, lines.get(0).length());
        assertTrue(lines.get(0).endsWith("  6.40"));
        assertTrue(lines.get(0).startsWith("2x   Coffee"));
    }

    @Test
    void keyValueFillsLine() {
        byte[] bytes = new POSDocument(POSPrinterProfile.GENERIC_58MM).keyValue("Total", "9.99").toBytes();
        assertTrue(latin1(bytes).contains("Total" + " ".repeat(32 - 9) + "9.99"));
        byte[] dotted = new POSDocument(POSPrinterProfile.GENERIC_58MM).add(new POSKeyValue("A", "B", POSStyle.DEFAULT, ".")).toBytes();
        assertTrue(latin1(dotted).contains("A " + ".".repeat(28) + " B"));
    }

    @Test
    void barcodeCommands() {
        byte[] bytes = new POSBarcode.Builder("ABC-123").setWidth(2).setHeight(60).setHriPosition(POSHriPosition.BOTH).build().toBytes();
        assertTrue(contains(bytes, 0x1d, 0x77, 2));
        assertTrue(contains(bytes, 0x1d, 0x68, 60));
        assertTrue(contains(bytes, 0x1d, 0x48, 3));
        assertTrue(contains(bytes, 0x1d, 0x6b, 73, 9, '{', 'B'));
    }

    @Test
    void barcodeValidation() {
        assertThrows(IllegalArgumentException.class, () -> new POSBarcode.Builder("12AB").setType(POSBarcodeType.EAN13).build());
        new POSBarcode.Builder("4006381333931").setType(POSBarcodeType.EAN13).build();
        new POSBarcode.Builder("12AB").setType(POSBarcodeType.EAN13).setValidate(false).build();
    }

    @Test
    void qrCodeCommands() {
        byte[] bytes = new POSQRCode.Builder("https://example.com").setSize(8).setErrorCorrection(POSQRCodeErrorCorrection.HIGH).build().toBytes();
        assertTrue(contains(bytes, 0x1d, 0x28, 0x6b, 4, 0, 49, 65, 50, 0));
        assertTrue(contains(bytes, 0x1d, 0x28, 0x6b, 3, 0, 49, 67, 8));
        assertTrue(contains(bytes, 0x1d, 0x28, 0x6b, 3, 0, 49, 69, 51));
        assertTrue(contains(bytes, 0x1d, 0x28, 0x6b, 22, 0, 49, 80, 48));
        assertTrue(contains(bytes, 0x1d, 0x28, 0x6b, 3, 0, 49, 81, 48));
        assertTrue(latin1(bytes).contains("https://example.com"));
    }

    @Test
    void other2DCodes() {
        byte[] bytes = new POSDocument().pdf417("PDF").dataMatrix("DM").aztec("AZ").maxiCode("MC").toBytes();
        assertTrue(contains(bytes, 0x1d, 0x28, 0x6b, 6, 0, 48, 80, 48));
        assertTrue(contains(bytes, 0x1d, 0x28, 0x6b, 5, 0, 54, 80, 48));
        assertTrue(contains(bytes, 0x1d, 0x28, 0x6b, 5, 0, 53, 80, 48));
        assertTrue(contains(bytes, 0x1d, 0x28, 0x6b, 5, 0, 50, 80, 48));
    }

    @Test
    void paperAndPeripherals() {
        byte[] bytes = new POSDocument().feed(4).feedDots(30).openCashDrawer(POSDrawerPin.PIN_5, 50, 250).beep(2, 3).cut().toBytes();
        assertTrue(contains(bytes, 0x1b, 0x64, 4));
        assertTrue(contains(bytes, 0x1b, 0x4a, 30));
        assertTrue(contains(bytes, 0x1b, 0x70, 1, 25, 125));
        assertTrue(contains(bytes, 0x1b, 0x42, 2, 3));
        assertTrue(contains(bytes, 0x1d, 0x56, 0));
    }

    @Test
    void partialCutFallsBackWhenUnsupported() {
        assertTrue(contains(new POSDocument(POSPrinterProfile.GENERIC_58MM).partialCut().toBytes(), 0x1d, 0x56, 0));
        assertTrue(contains(new POSDocument(POSPrinterProfile.GENERIC_80MM).partialCut().toBytes(), 0x1d, 0x56, 1));
    }

    @Test
    void rasterImagePackedMsbFirst() {
        POSBitmap bmp = POSBitmap.fromFunction(16, 2, (x, y) -> x < 8 ? 0 : 255);
        byte[] bytes = new POSImage.Builder(bmp).setDithering(POSDithering.THRESHOLD).build().toBytes();
        assertTrue(contains(bytes, 0x1d, 0x76, 0x30, 0, 2, 0, 2, 0, 0xff, 0x00, 0xff, 0x00));
    }

    @Test
    void imageScaledToPaper() {
        POSBitmap bmp = POSBitmap.fromFunction(1000, 10, (x, y) -> 0);
        byte[] bytes = new POSImage.Builder(bmp).build().toBytes(POSContext.of(POSPrinterProfile.GENERIC_58MM));
        assertTrue(contains(bytes, 0x1d, 0x76, 0x30, 0, 48, 0));
    }

    @Test
    void graphicsAndColumnModes() {
        POSBitmap bmp = POSBitmap.fromFunction(8, 24, (x, y) -> 0);
        assertTrue(contains(new POSImage.Builder(bmp).setMode(POSImageMode.GRAPHICS).build().toBytes(), 0x1d, 0x28, 0x4c));
        assertTrue(contains(new POSImage.Builder(bmp).setMode(POSImageMode.COLUMN).build().toBytes(), 0x1b, 0x2a, 33, 8, 0, 0xff, 0xff, 0xff));
    }

    @Test
    void bitmapFromBufferedImageHandlesTransparency() {
        BufferedImage img = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, 0xFF000000);
        img.setRGB(1, 0, 0x00000000);
        POSBitmap bmp = POSBitmap.fromImage(img);
        assertEquals(0, bmp.getGray(0, 0));
        assertEquals(255, bmp.getGray(1, 0));
    }

    @Test
    void pageMode() {
        byte[] bytes = new POSDocument().page(new POSPageMode(0, 0, -1, 200, POSPageDirection.BOTTOM_TO_TOP), p -> p.text("A", 10, 20)).toBytes();
        assertTrue(contains(bytes, 0x1b, 0x4c, 0x1b, 0x54, 1, 0x1b, 0x57, 0, 0, 0, 0, 0x40, 0x02, 200, 0));
        assertTrue(contains(bytes, 0x1b, 0x24, 10, 0, 0x1d, 0x24, 20, 0));
        assertTrue(contains(bytes, 0x1b, 0x0c, 0x1b, 0x53));
    }

    @Test
    void commandsValidateRanges() {
        assertThrows(IllegalArgumentException.class, () -> POSCommand.size(9, 1));
        assertThrows(IllegalArgumentException.class, () -> POSStyle.DEFAULT.size(0));
    }
}
