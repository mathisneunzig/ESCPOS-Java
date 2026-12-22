package de.neunziglabs.escpos;

/** Thrown when a print job cannot be sent or the printer does not answer. */
public class POSException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public POSException(String message) {
        super(message);
    }

    public POSException(String message, Throwable cause) {
        super(message, cause);
    }
}
