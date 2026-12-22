package de.neunziglabs.escpos.connection;

import java.io.IOException;

/** Moves bytes to (and, where possible, from) a printer. */
public interface POSConnection extends AutoCloseable {
    void write(byte[] data) throws IOException;

    /** Read exactly {@code length} bytes, waiting at most {@code timeoutMs}. */
    default byte[] read(int length, int timeoutMs) throws IOException {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " cannot read from the printer");
    }

    default boolean canRead() {
        return false;
    }

    @Override
    default void close() throws IOException {
    }
}
