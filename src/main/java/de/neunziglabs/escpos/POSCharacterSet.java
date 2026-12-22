package de.neunziglabs.escpos;

/** International character set (ESC R). */
public enum POSCharacterSet {
    USA(0),
    FRANCE(1),
    GERMANY(2),
    UK(3),
    DENMARK_I(4),
    SWEDEN(5),
    ITALY(6),
    SPAIN_I(7),
    JAPAN(8),
    NORWAY(9),
    DENMARK_II(10),
    SPAIN_II(11),
    LATIN_AMERICA(12),
    KOREA(13),
    SLOVENIA_CROATIA(14),
    CHINA(15),
    VIETNAM(16),
    ARABIA(17),
    INDIA_DEVANAGARI(66),
    INDIA_BENGALI(67),
    INDIA_TAMIL(68),
    INDIA_TELUGU(69),
    INDIA_ASSAMESE(70),
    INDIA_ORIYA(71),
    INDIA_KANNADA(72),
    INDIA_MALAYALAM(73),
    INDIA_GUJARATI(74),
    INDIA_PUNJABI(75),
    INDIA_MARATHI(82);

    private final int value;

    POSCharacterSet(int value) {
        this.value = value;
    }

    /** The parameter byte sent to the printer. */
    public int getValue() {
        return value;
    }
}
