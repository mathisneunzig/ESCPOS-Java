package de.neunziglabs.escpos.connection;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintException;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;

/** Sends raw bytes through an installed printer (javax.print). Write-only. */
public class PrintServiceConnection implements POSConnection {
    private final PrintService service;

    public PrintServiceConnection(PrintService service) {
        if (service == null) {
            throw new IllegalArgumentException("PrintService must not be null");
        }
        this.service = service;
    }

    /** Find an installed printer by name (case-insensitive). */
    public static PrintServiceConnection byName(String name) {
        PrintService service = find(name);
        if (service == null) {
            throw new IllegalArgumentException("Printer not found: " + name + ". Installed printers: " + names());
        }
        return new PrintServiceConnection(service);
    }

    public static PrintService find(String name) {
        for (PrintService s : PrintServiceLookup.lookupPrintServices(null, null)) {
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }

    /** Names of all installed printers. */
    public static List<String> names() {
        List<String> out = new ArrayList<>();
        for (PrintService s : PrintServiceLookup.lookupPrintServices(null, null)) {
            out.add(s.getName());
        }
        return out;
    }

    public PrintService getService() {
        return service;
    }

    @Override
    public void write(byte[] data) throws IOException {
        DocPrintJob job = service.createPrintJob();
        try {
            job.print(new SimpleDoc(data, DocFlavor.BYTE_ARRAY.AUTOSENSE, null), null);
        } catch (PrintException e) {
            throw new IOException("Printing on " + service.getName() + " failed", e);
        }
    }
}
