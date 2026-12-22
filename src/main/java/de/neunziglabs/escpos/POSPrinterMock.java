package de.neunziglabs.escpos;

import de.neunziglabs.escpos.connection.MockConnection;
import java.util.List;

/** Collects print jobs in memory instead of printing. Ignores {@link POSConfig}. */
public class POSPrinterMock extends POSPrinter {
    private final MockConnection mock;

    public POSPrinterMock(int... statusResponses) {
        this(new MockConnection(statusResponses));
    }

    private POSPrinterMock(MockConnection mock) {
        super(mock);
        this.mock = mock;
    }

    @Override
    public void print(POSComponent component) {
        mock.write(component.toBytes());
    }

    @Override
    public void print(byte[] data) {
        mock.write(data);
    }

    public List<byte[]> getPrintedData() {
        return mock.getJobs();
    }

    public void clearPrintedData() {
        mock.getJobs().clear();
    }
}
