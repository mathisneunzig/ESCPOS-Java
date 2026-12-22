package de.neunziglabs.escpos;

import java.nio.charset.Charset;
import java.util.Objects;

/**
 * A printer code page: the number selected with ESC t and the Java charset
 * used to encode text. Multi-byte code pages (Chinese, Japanese, Korean)
 * switch the printer to kanji mode (FS &amp;) instead.
 *
 * <p>The numbers follow the Epson standard. If your printer uses other
 * numbers, create the code page with {@link #custom(String, int, String)}.
 */
public final class POSCodePage {
    public static final POSCodePage PC437 = new POSCodePage("PC437", 0, "IBM437", false);
    public static final POSCodePage PC850 = new POSCodePage("PC850", 2, "IBM850", false);
    public static final POSCodePage PC860 = new POSCodePage("PC860", 3, "IBM860", false);
    public static final POSCodePage PC863 = new POSCodePage("PC863", 4, "IBM863", false);
    public static final POSCodePage PC865 = new POSCodePage("PC865", 5, "IBM865", false);
    public static final POSCodePage PC857 = new POSCodePage("PC857", 13, "IBM857", false);
    public static final POSCodePage PC737 = new POSCodePage("PC737", 14, "IBM737", false);
    public static final POSCodePage ISO8859_7 = new POSCodePage("ISO8859_7", 15, "ISO-8859-7", false);
    public static final POSCodePage WPC1252 = new POSCodePage("WPC1252", 16, "windows-1252", false);
    public static final POSCodePage PC866 = new POSCodePage("PC866", 17, "IBM866", false);
    public static final POSCodePage PC852 = new POSCodePage("PC852", 18, "IBM852", false);
    public static final POSCodePage PC858 = new POSCodePage("PC858", 19, "IBM00858", false);
    public static final POSCodePage WPC775 = new POSCodePage("WPC775", 33, "IBM775", false);
    public static final POSCodePage PC855 = new POSCodePage("PC855", 34, "IBM855", false);
    public static final POSCodePage PC861 = new POSCodePage("PC861", 35, "IBM861", false);
    public static final POSCodePage PC862 = new POSCodePage("PC862", 36, "IBM862", false);
    public static final POSCodePage PC864 = new POSCodePage("PC864", 37, "IBM864", false);
    public static final POSCodePage PC869 = new POSCodePage("PC869", 38, "IBM869", false);
    public static final POSCodePage ISO8859_2 = new POSCodePage("ISO8859_2", 39, "ISO-8859-2", false);
    public static final POSCodePage ISO8859_15 = new POSCodePage("ISO8859_15", 40, "ISO-8859-15", false);
    public static final POSCodePage WPC1250 = new POSCodePage("WPC1250", 45, "windows-1250", false);
    public static final POSCodePage WPC1251 = new POSCodePage("WPC1251", 46, "windows-1251", false);
    public static final POSCodePage WPC1253 = new POSCodePage("WPC1253", 47, "windows-1253", false);
    public static final POSCodePage WPC1254 = new POSCodePage("WPC1254", 48, "windows-1254", false);
    public static final POSCodePage WPC1255 = new POSCodePage("WPC1255", 49, "windows-1255", false);
    public static final POSCodePage WPC1256 = new POSCodePage("WPC1256", 50, "windows-1256", false);
    public static final POSCodePage WPC1257 = new POSCodePage("WPC1257", 51, "windows-1257", false);
    public static final POSCodePage WPC1258 = new POSCodePage("WPC1258", 52, "windows-1258", false);

    /** Simplified Chinese printers (kanji mode). */
    public static final POSCodePage GB18030 = new POSCodePage("GB18030", -1, "GB18030", true);
    /** Traditional Chinese printers (kanji mode). */
    public static final POSCodePage BIG5 = new POSCodePage("BIG5", -1, "Big5", true);
    /** Japanese printers (kanji mode). */
    public static final POSCodePage SHIFT_JIS = new POSCodePage("SHIFT_JIS", -1, "Shift_JIS", true);
    /** Korean printers (kanji mode). */
    public static final POSCodePage EUC_KR = new POSCodePage("EUC_KR", -1, "EUC-KR", true);

    private final String name;
    private final int id;
    private final Charset charset;
    private final boolean multiByte;

    private POSCodePage(String name, int id, String charset, boolean multiByte) {
        this.name = name;
        this.id = id;
        this.charset = Charset.forName(charset);
        this.multiByte = multiByte;
    }

    /** A single-byte code page with a printer-specific number. */
    public static POSCodePage custom(String name, int id, String charsetName) {
        return new POSCodePage(name, POSCommand.check(id, 0, 255, "code page"), charsetName, false);
    }

    /** A multi-byte code page used in kanji mode. */
    public static POSCodePage multiByte(String name, String charsetName) {
        return new POSCodePage(name, -1, charsetName, true);
    }

    public String getName() { return name; }

    /** The ESC t number, or -1 for multi-byte code pages. */
    public int getId() { return id; }

    public Charset getCharset() { return charset; }

    public boolean isMultiByte() { return multiByte; }

    /** The command that selects this code page. */
    public byte[] selectCommand() {
        return multiByte ? POSCommand.kanjiMode(true) : POSCommand.codePage(id);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof POSCodePage other && other.id == id && other.charset.equals(charset) && other.multiByte == multiByte;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, charset, multiByte);
    }

    @Override
    public String toString() {
        return name;
    }
}
