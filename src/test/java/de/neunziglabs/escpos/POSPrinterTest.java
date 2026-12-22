package de.neunziglabs.escpos;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.neunziglabs.escpos.connection.MockConnection;
import de.neunziglabs.escpos.connection.StreamConnection;
import java.io.ByteArrayOutputStream;
import javax.print.Doc;
import javax.print.DocPrintJob;
import javax.print.PrintService;
import javax.print.attribute.PrintRequestAttributeSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class POSPrinterTest {

    @AfterEach
    void enablePrinting() {
        POSConfig.setDisablePrinting(false);
    }

    @Test
    void printsThroughPrintService() throws Exception {
        PrintService service = mock(PrintService.class);
        DocPrintJob job = mock(DocPrintJob.class);
        when(service.createPrintJob()).thenReturn(job);
        new POSPrinter(service).print(new POSDocument().text("Hello"));
        verify(job).print(any(Doc.class), any());
    }

    @Test
    void printFailureBecomesPOSException() throws Exception {
        PrintService service = mock(PrintService.class);
        DocPrintJob job = mock(DocPrintJob.class);
        when(service.createPrintJob()).thenReturn(job);
        when(service.getName()).thenReturn("Test");
        org.mockito.Mockito.doThrow(new javax.print.PrintException("offline")).when(job).print(any(Doc.class), any(PrintRequestAttributeSet.class));
        assertThrows(POSException.class, () -> new POSPrinter(service).print(new POSDocument()));
    }

    @Test
    void writesToStream() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        POSDocument doc = new POSDocument().text("x");
        new POSPrinter(new StreamConnection(out)).print(doc);
        assertArrayEquals(doc.toBytes(), out.toByteArray());
    }

    @Test
    void readsStatus() {
        MockConnection conn = new MockConnection(0x16, 0x12, 0x12, 0x12);
        POSStatus status = new POSPrinter(conn).getStatus();
        assertTrue(status.isOnline());
        assertFalse(status.isPaperOut());
        assertTrue(status.isReady());
        assertEquals(4, conn.getJobs().size());
        assertArrayEquals(new byte[] {0x10, 0x04, 4}, conn.getLastJob());

        POSStatus bad = new POSStatus(0x1e, 0x16, 0x12, 0x72);
        assertFalse(bad.isOnline());
        assertTrue(bad.isCoverOpen());
        assertTrue(bad.isPaperOut());
        assertFalse(bad.isReady());
    }

    @Test
    void disablePrinting() {
        MockConnection conn = new MockConnection();
        POSConfig.setDisablePrinting(true);
        assertTrue(POSConfig.isPrintingDisabled());
        new POSPrinter(conn).print(new POSDocument());
        assertDoesNotThrow(() -> new POSPrinter((PrintService) null).print(new POSDocument()));
        assertEquals(0, conn.getJobs().size());
    }

    @Test
    void mockCollectsJobs() {
        POSPrinterMock mock = new POSPrinterMock();
        mock.print(new POSReceipt.Builder().setTitle("Test").addComponent(new POSText.Builder("Line").build()).build());
        assertEquals(1, mock.getPrintedData().size());
        mock.clearPrintedData();
        assertEquals(0, mock.getPrintedData().size());
    }
}
