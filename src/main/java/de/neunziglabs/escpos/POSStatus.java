package de.neunziglabs.escpos;

/** The printer's real-time status (DLE EOT 1-4). */
public record POSStatus(int printerByte, int offlineByte, int errorByte, int paperByte) {
    private static boolean bit(int b, int n) {
        return (b & (1 << n)) != 0;
    }

    public boolean isOnline() { return !bit(printerByte, 3); }
    public boolean isDrawerKickHigh() { return bit(printerByte, 2); }
    public boolean isCoverOpen() { return bit(offlineByte, 2); }
    public boolean isFeedButtonPressed() { return bit(offlineByte, 3); }
    public boolean isPaperEndStop() { return bit(offlineByte, 5); }
    public boolean isErrorOccurred() { return bit(offlineByte, 6); }
    public boolean isRecoverableError() { return bit(errorByte, 2); }
    public boolean isCutterError() { return bit(errorByte, 3); }
    public boolean isUnrecoverableError() { return bit(errorByte, 5); }
    public boolean isAutoRecoverableError() { return bit(errorByte, 6); }
    public boolean isPaperNearEnd() { return bit(paperByte, 2) || bit(paperByte, 3); }
    public boolean isPaperOut() { return bit(paperByte, 5) || bit(paperByte, 6); }

    /** Online, cover closed, paper loaded and no error. */
    public boolean isReady() {
        return isOnline() && !isCoverOpen() && !isPaperOut() && !isErrorOccurred();
    }
}
