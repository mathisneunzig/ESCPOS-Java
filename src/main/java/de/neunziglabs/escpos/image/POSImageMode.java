package de.neunziglabs.escpos.image;

/** Command used to send an image. */
public enum POSImageMode {
    /** GS v 0: supported by almost every printer. */
    RASTER,
    /** GS ( L: graphics command of newer Epson printers. */
    GRAPHICS,
    /** ESC *: column format for very old printers. */
    COLUMN
}
