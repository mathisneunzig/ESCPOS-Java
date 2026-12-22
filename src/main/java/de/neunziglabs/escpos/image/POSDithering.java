package de.neunziglabs.escpos.image;

/** How a grayscale image is turned into black and white dots. */
public enum POSDithering {
    /** Every pixel darker than the threshold is black. Best for logos and line art. */
    THRESHOLD,
    /** Error diffusion; best for photos. */
    FLOYD_STEINBERG,
    /** Lighter error diffusion with more contrast. */
    ATKINSON,
    /** 4×4 Bayer matrix; regular pattern. */
    ORDERED
}
