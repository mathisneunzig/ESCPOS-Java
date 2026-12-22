package de.neunziglabs.escpos;

/** Something that can print documents. */
public interface POSPrinterInterface {
    void print(POSDocument document);
}
