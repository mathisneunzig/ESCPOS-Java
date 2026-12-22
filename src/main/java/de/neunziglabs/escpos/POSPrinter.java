package de.neunziglabs.escpos;

import de.neunziglabs.escpos.connection.NetworkConnection;
import de.neunziglabs.escpos.connection.POSConnection;
import de.neunziglabs.escpos.connection.PrintServiceConnection;
import java.io.IOException;
import java.util.Objects;
import javax.print.PrintService;

/**
 * Sends documents to a printer through a {@link POSConnection}.
 *
 * <pre>{@code
 * try (POSPrinter printer = POSPrinter.network("192.168.1.50")) {
 *     printer.print(document);
 * }
 * }</pre>
 */
public class POSPrinter implements POSPrinterInterface, AutoCloseable {
    private final POSConnection connection;

    public POSPrinter(POSConnection connection) {
        this.connection = Objects.requireNonNull(connection, "connection");
    }

    /** Version 1 constructor: print through an installed printer. {@code null} is allowed while printing is disabled. */
    public POSPrinter(PrintService printService) {
        this.connection = printService == null ? null : new PrintServiceConnection(printService);
    }

    /** An installed printer, looked up by name. */
    public static POSPrinter byName(String printerName) {
        return new POSPrinter(PrintServiceConnection.byName(printerName));
    }

    /** A network printer on port 9100. */
    public static POSPrinter network(String host) {
        return new POSPrinter(new NetworkConnection(host));
    }

    public POSConnection getConnection() {
        return connection;
    }

    @Override
    public void print(POSDocument document) {
        print((POSComponent) document);
    }

    /** Print any component; a lone component is encoded with the default 80 mm profile. */
    public void print(POSComponent component) {
        if (POSConfig.isPrintingDisabled()) {
            return;
        }
        print(component.toBytes());
    }

    /** Send raw bytes. */
    public void print(byte[] data) {
        if (POSConfig.isPrintingDisabled()) {
            return;
        }
        if (connection == null) {
            throw new IllegalStateException("No print service available");
        }
        try {
            connection.write(data);
        } catch (IOException e) {
            throw new POSException("Printing failed: " + e.getMessage(), e);
        }
    }

    /** Read the real-time status. Needs a connection that can read (network, file, stream). */
    public POSStatus getStatus() {
        return getStatus(2000);
    }

    public POSStatus getStatus(int timeoutMs) {
        if (connection == null || !connection.canRead()) {
            throw new UnsupportedOperationException("This connection cannot read status from the printer");
        }
        int[] bytes = new int[4];
        try {
            for (int n = 1; n <= 4; n++) {
                connection.write(POSCommand.realtimeStatus(n));
                bytes[n - 1] = connection.read(1, timeoutMs)[0] & 0xFF;
            }
        } catch (IOException e) {
            throw new POSException("Could not read printer status: " + e.getMessage(), e);
        }
        return new POSStatus(bytes[0], bytes[1], bytes[2], bytes[3]);
    }

    public void openCashDrawer() {
        print(POSCommand.cashDrawer(POSDrawerPin.PIN_2, 100, 500));
    }

    public void cut(POSCutMode mode) {
        print(POSCommand.cut(mode));
    }

    public void beep(int times, int duration) {
        print(POSCommand.beep(times, duration));
    }

    @Override
    public void close() {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (IOException e) {
            throw new POSException("Could not close connection", e);
        }
    }
}
