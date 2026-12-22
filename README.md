# ESC/POS for Java

A dependency-free Java 17+ library for ESC/POS receipt printers (Epson, Star in ESC/POS mode, Bixolon, Xprinter, and most generic 58 mm / 80 mm printers). It builds print jobs and sends them over the network, to a device file, through an installed printer (`javax.print`) or to any stream.

- **Text**: bold, underline (single/double), double-strike, fonts A–C, sizes 1–8 × 1–8, inverted, upside-down, rotated, red/black, character and line spacing
- **Layout**: alignment, word-wrapping paragraphs, tables with wrapping columns, key/value lines, separators, page mode with absolute positioning and rotation
- **Code pages**: 28 single-byte code pages with automatic fallbacks (`€` → `EUR` when the code page has no euro sign), plus GB18030, Big5, Shift_JIS and EUC-KR in kanji mode, and `{EUR}`-style placeholders
- **Barcodes**: UPC-A/E, EAN-13/8, CODE39, ITF, CODABAR, CODE93, CODE128, GS1-128, GS1 DataBar, with data validation, height, width and HRI text position
- **2D codes**: QR (model 1, 2 and micro), PDF417, DataMatrix, Aztec, MaxiCode
- **Images**: any ImageIO format, scaling, Floyd–Steinberg / Atkinson / ordered / threshold dithering, raster (`GS v 0`), graphics (`GS ( L`) or column (`ESC *`) mode, NV logos
- **Hardware**: full and partial cut, cash drawer, buzzer, real-time status (paper, cover, errors)
- **Connections**: TCP/IP (port 9100), USB/serial device files, installed printers, streams, and a mock for tests
- **Printer profiles** for paper width and features
- **Presets**: receipt, list, kitchen ticket, event ticket or voucher, report, address label

## Installation

```xml
<dependency>
  <groupId>de.neunziglabs</groupId>
  <artifactId>escpos</artifactId>
  <version>2.0.0</version>
</dependency>
```

## Quick start

```java
import de.neunziglabs.escpos.*;

POSDocument doc = new POSDocument(POSPrinterProfile.GENERIC_80MM, POSCodePage.PC858)
    .heading("Hello printer")
    .text("Centred and bold", POSStyle.DEFAULT.bold().center())
    .keyValue("Total", "12,50 €", POSStyle.DEFAULT.bold())
    .qrCode("https://example.com")
    .cut();

try (POSPrinter printer = POSPrinter.network("192.168.1.50")) {
    printer.print(doc);
}
```

## Presets

Each preset is a builder. `build()` returns a normal `POSDocument`, so you can add more content before printing. All presets share `profile(...)`, `codePage(...)`, `cut(...)`, `openCashDrawer(...)` and `beep(...)`.

### Receipt

```java
import de.neunziglabs.escpos.preset.ReceiptPreset;

POSDocument receipt = new ReceiptPreset(Locale.GERMANY, "EUR")
    .codePage(POSCodePage.PC858)
    .store("Café Mondo", "Hauptstraße 1", "69117 Heidelberg")
    .logo(POSBitmap.fromFile(new File("logo.png")))
    .info("Receipt", "#1042")
    .item("Cappuccino", 2, 3.20, 19)           // name, quantity, unit price, tax rate %
    .item("Croissant", 1, 2.50, 7)
    .discountPercent("Loyalty card", 10)
    .payment("Cash", 20)
    .qrCode("https://example.com/receipt/1042")
    .footer("Thank you for your visit!")
    .openCashDrawer(true)
    .build();
```

Amounts are calculated with `BigDecimal`. Taxes come from each item's rate and are shown as included in the price (EU style); call `.taxesOnTop()` for US-style sales tax or `.taxes(...)` to set the tax lines yourself. `.totals()` returns subtotal, discounts, taxes, total, change and amount due.

### List

```java
import de.neunziglabs.escpos.preset.ListPreset;

new ListPreset(ListPreset.Style.CHECKBOX)   // BULLET, NUMBERED, CHECKBOX, DASH, PLAIN
    .title("Shopping list")
    .date()
    .section("Fruit")
    .item("Apples", "6")
    .checkedItem("Bananas")
    .subItem("Organic")
    .build();
```

### More presets

| Preset | Use |
|---|---|
| `KitchenTicketPreset` | Large order tickets with modifiers, notes and courses. Beeps by default. |
| `TicketPreset` | Event tickets, vouchers and coupons with a big QR, Aztec, PDF417, DataMatrix or barcode. |
| `ReportPreset` | Key/value reports with sections and tables, e.g. an end-of-day (Z) report. |
| `AddressLabelPreset` | Shipping labels in `POSAddressFormat.EU`, `UK`, `US` or `JAPAN` order (or your own), with a tracking barcode. |

[`PresetsExample`](src/test/java/de/neunziglabs/escpos/examples/PresetsExample.java) prints all of them.

## Building documents

```java
doc.text("Line", POSStyle.DEFAULT.bold().underline(POSUnderline.DOUBLE).font(POSFont.B).size(2).invert().right())
   .inline("No line break ", POSStyle.DEFAULT).text("then the rest")
   .paragraph("Long text that wraps at the paper edge ...")
   .heading("Title").subheading("Subtitle")
   .separator("=")
   .add(new POSKeyValue("Subtotal", "9,99 €", POSStyle.DEFAULT, "."))
   .table(new POSTable(Column.fixed(4), Column.flex(), Column.fixed(8, POSTextAlignment.RIGHT))
       .header("Qty", "Item", "Price").headerSeparator("-")
       .addRow("2x", "Coffee", "6.40"))
   .barcode(new POSBarcode.Builder("4006381333931").setType(POSBarcodeType.EAN13).setHeight(80).setHriPosition(POSHriPosition.BELOW).build())
   .qrCode(new POSQRCode.Builder("data").setSize(6).setErrorCorrection(POSQRCodeErrorCorrection.HIGH).build())
   .pdf417("data").dataMatrix("data").aztec("data").maxiCode("data")
   .image(new POSImage.Builder(new File("logo.png")).setWidth(300).setDithering(POSDithering.ATKINSON).build())
   .nvGraphic("LG")
   .page(new POSPageMode(0, 0, -1, 300, POSPageDirection.BOTTOM_TO_TOP), p -> p.text("Rotated", 0, 40))
   .feed(2).feedDots(30)
   .beep(2, 1)
   .openCashDrawer()
   .partialCut()
   .raw(POSCommand.characterSpacing(2));
```

`POSCommand` has every low-level command as a `byte[]`. `doc.toHex()` gives a readable dump.

### Text encoding

Set the code page the printer uses; the library sends `ESC t` and encodes text to match. Characters the code page lacks are replaced by a close ASCII equivalent, or `?`, and tables stay aligned. `POSCodePage.custom(name, id, charset)` covers printers that number their code pages differently. For Chinese, Japanese and Korean printers, use `POSCodePage.GB18030`, `BIG5`, `SHIFT_JIS` or `EUC_KR`; wide characters count as two columns.

### Printer profiles

`POSPrinterProfile` sets characters per line, image width and supported features: `GENERIC_58MM`, `GENERIC_80MM`, `EPSON_TM_T20`, `EPSON_TM_T88`, `EPSON_TM_M30`, `EPSON_TM_U220`, `STAR_TSP100_ESCPOS`, `BIXOLON_SRP350`, `XPRINTER_58`, `XPRINTER_80`, or your own via `GENERIC_80MM.withColumns(42, 56, 56).withWidthDots(512)`.

## Connections

```java
new POSPrinter(new NetworkConnection("192.168.1.50", 9100));
new POSPrinter(new FileConnection("/dev/usb/lp0"));      // or "\\\\.\\COM3" on Windows
POSPrinter.byName("EPSON_TM_T20");                       // installed printer (javax.print)
new POSPrinter(new StreamConnection(out, in));           // e.g. a serial port library
```

`PrintServiceConnection.names()` lists installed printers.

### Status

Network, file and stream connections can read from the printer:

```java
POSStatus status = printer.getStatus();
if (status.isPaperOut()) { ... }
status.isReady(); status.isCoverOpen(); status.isPaperNearEnd(); status.isCutterError();
```

## Testing

```java
POSPrinterMock mock = new POSPrinterMock();
mock.print(doc);
mock.getPrintedData();          // List<byte[]>

POSConfig.setDisablePrinting(true); // every POSPrinter skips printing
```

## Upgrading from 1.x

- Code using `POSReceipt.Builder`, `POSText.Builder`, `POSBarcode.Builder`, `POSQRCode.Builder`, `POSAddress.Builder` and the version 1 enums still compiles.
- `POSComponent` is now an interface with `write(POSContext, ByteArrayOutputStream)`.
- The address strategy classes are replaced by `POSAddressFormat` (`POSAddressType.JAPAN` now works).
- Printing errors throw `POSException` instead of being printed to the console.
- Documents start with `ESC @` and `ESC t` instead of the old filler bytes.
- The demo classes moved to `src/test`.

## Building

```bash
./mvnw verify
```

Releases are signed and published to Maven Central with `./mvnw deploy -Prelease`.

## Feature requests

Report bugs in this repository. Feature requests that affect every language go to the central repository: [mathisneunzig/ESCPOS](https://github.com/mathisneunzig/ESCPOS/issues).

## License

MIT
