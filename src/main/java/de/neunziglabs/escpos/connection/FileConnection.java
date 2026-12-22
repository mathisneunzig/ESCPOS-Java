package de.neunziglabs.escpos.connection;

import java.io.IOException;
import java.io.RandomAccessFile;

/**
 * A device file: {@code /dev/usb/lp0}, {@code /dev/ttyUSB0}, or {@code \\.\COM3}
 * on Windows. Reading works when the driver supports it.
 */
public class FileConnection implements POSConnection {
    private final String path;
    private RandomAccessFile file;

    public FileConnection(String path) {
        this.path = path;
    }

    private RandomAccessFile file() throws IOException {
        if (file == null) {
            file = new RandomAccessFile(path, "rw");
        }
        return file;
    }

    @Override
    public synchronized void write(byte[] data) throws IOException {
        file().write(data);
    }

    @Override
    public synchronized byte[] read(int length, int timeoutMs) throws IOException {
        byte[] buf = new byte[length];
        int got = 0;
        long end = System.currentTimeMillis() + timeoutMs;
        while (got < length) {
            int n = file().read(buf, got, length - got);
            if (n > 0) {
                got += n;
            } else {
                if (System.currentTimeMillis() > end) {
                    throw new IOException("Timed out waiting for printer response");
                }
                try {
                    Thread.sleep(20);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Interrupted", e);
                }
            }
        }
        return buf;
    }

    @Override
    public boolean canRead() {
        return true;
    }

    @Override
    public synchronized void close() throws IOException {
        if (file != null) {
            file.close();
            file = null;
        }
    }
}
