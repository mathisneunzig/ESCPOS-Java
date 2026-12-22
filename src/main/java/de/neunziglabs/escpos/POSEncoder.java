package de.neunziglabs.escpos;

import java.nio.charset.CharsetEncoder;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

/**
 * Encodes text for a code page. Characters the code page cannot print are
 * replaced by an ASCII spelling ("€" becomes "EUR"), then by the letter
 * without accents, and finally by the replacement string.
 */
public final class POSEncoder {
    private static final Map<String, String> TRANSLITERATIONS = new HashMap<>();

    static {
        String[] pairs = {
            "€", "EUR", "£", "GBP", "¥", "JPY", "₹", "INR", "₽", "RUB", "₩", "KRW", "₺", "TRY", "₪", "ILS",
            "₫", "VND", "₴", "UAH", "₱", "PHP", "฿", "THB", "¢", "c",
            "Ä", "Ae", "Ö", "Oe", "Ü", "Ue", "ä", "ae", "ö", "oe", "ü", "ue", "ß", "ss",
            "Æ", "AE", "æ", "ae", "Œ", "OE", "œ", "oe", "Ø", "O", "ø", "o", "Å", "A", "å", "a",
            "Ł", "L", "ł", "l", "Đ", "D", "đ", "d", "Þ", "Th", "þ", "th",
            "‘", "'", "’", "'", "‚", ",", "“", "\"", "”", "\"", "„", "\"", "«", "<<", "»", ">>",
            "–", "-", "—", "-", "…", "...", "•", "*", "·", ".", "×", "x", "÷", "/",
            "©", "(c)", "®", "(R)", "™", "TM", "°", "o", "½", "1/2", "¼", "1/4", "¾", "3/4",
            "\u00a0", " ", "\u2009", " ", "\u202f", " ", "✓", "v", "✔", "v", "☐", "[ ]", "☑", "[x]"
        };
        for (int i = 0; i < pairs.length; i += 2) {
            TRANSLITERATIONS.put(pairs[i], pairs[i + 1]);
        }
    }

    private final POSCodePage codePage;
    private final String replacement;
    private final CharsetEncoder encoder;

    public POSEncoder(POSCodePage codePage) {
        this(codePage, "?");
    }

    public POSEncoder(POSCodePage codePage, String replacement) {
        this.codePage = codePage;
        this.replacement = replacement;
        this.encoder = codePage.getCharset().newEncoder();
    }

    public POSCodePage getCodePage() {
        return codePage;
    }

    public boolean canEncode(String ch) {
        return encoder.canEncode(ch);
    }

    private boolean canEncodeAll(String s) {
        return s.codePoints().allMatch(cp -> canEncode(new String(Character.toChars(cp))));
    }

    /** The text as it will be printed, with fallbacks applied. Layout code measures this string. */
    public String normalize(String text) {
        StringBuilder out = new StringBuilder(text.length());
        text.codePoints().forEach(cp -> {
            String ch = new String(Character.toChars(cp));
            if (cp == '\n' || canEncode(ch)) {
                out.append(ch);
                return;
            }
            String translit = TRANSLITERATIONS.get(ch);
            if (translit != null && canEncodeAll(translit)) {
                out.append(translit);
                return;
            }
            String stripped = Normalizer.normalize(ch, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
            if (!stripped.isEmpty() && !stripped.equals(ch) && canEncodeAll(stripped)) {
                out.append(stripped);
                return;
            }
            out.append(replacement);
        });
        return out.toString();
    }

    public byte[] encode(String text) {
        return normalize(text).getBytes(codePage.getCharset());
    }

    /**
     * Width of a string in printer columns: East Asian wide characters count
     * as two columns, everything else as one.
     */
    public static int width(String text) {
        return text.codePoints().map(cp -> isWide(cp) ? 2 : 1).sum();
    }

    static boolean isWide(int cp) {
        return (cp >= 0x1100 && cp <= 0x115F) || (cp >= 0x2E80 && cp <= 0xA4CF) || (cp >= 0xAC00 && cp <= 0xD7A3)
            || (cp >= 0xF900 && cp <= 0xFAFF) || (cp >= 0xFE30 && cp <= 0xFE4F) || (cp >= 0xFF00 && cp <= 0xFF60)
            || (cp >= 0xFFE0 && cp <= 0xFFE6) || (cp >= 0x20000 && cp <= 0x3FFFD);
    }
}
