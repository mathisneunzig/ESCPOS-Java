package de.neunziglabs.escpos.connection;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Wraps any output stream (and optionally an input stream), e.g. from a serial port library. */
public class StreamConnection implements POSConnection {
    private final OutputStream out;
    private final InputStream in;

    public StreamConnection(OutputStream out) {
        this(out, null);
    }

    public StreamConnection(OutputStream out, InputStream in) {
        this.out = out;
        this.in = in;
    }

    @Override
    public void write(byte[] data) throws IOException {
        out.write(data);
        out.flush();
    }

    @Override
    public byte[] read(int length, int timeoutMs) throws IOException {
        if (in == null) {
            return POSConnection.super.read(length, timeoutMs);
        }
        byte[] buf = new byte[length];
        int got = 0;
        long end = System.currentTimeMillis() + timeoutMs;
        while (got < length) {
            if (in.available() > 0) {
                int n = in.read(buf, got, length - got);
                if (n < 0) {
                    throw new IOException("Stream closed");
                }
                got += n;
            } else if (System.currentTimeMillis() > end) {
                throw new IOException("Timed out waiting for printer response");
            } else {
                try {
                    Thread.sleep(10);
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
        return in != null;
    }

    @Override
    public void close() throws IOException {
        out.close();
        if (in != null) {
            in.close();
        }
    }
}
