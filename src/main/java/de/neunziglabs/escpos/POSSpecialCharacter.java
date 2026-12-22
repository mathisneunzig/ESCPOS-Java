package de.neunziglabs.escpos;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Placeholders such as {@code {EUR}} that can be written inside text and are
 * replaced by the matching symbol. Symbols the code page cannot print fall
 * back to an ASCII spelling (for example "EUR").
 */
public enum POSSpecialCharacter {
    USD("$"), EUR("€"), GBP("£"), JPY("¥"), CNY("¥"), CHF("CHF"), INR("₹"), RUB("₽"), BRL("R$"),
    ZAR("R"), HKD("HK$"), PLN("zł"), DKK("kr"), NOK("kr"), SEK("kr"), ISK("kr"), FOK("kr"),
    AUD("A$"), BSD("B$"), BBD("Bds$"), BZD("BZ$"), BMD("Ber$"), BND("B$"), CAD("C$"), KYD("CI$"),
    XCD("EC$"), FJD("FJ$"), GYD("G$"), JMD("J$"), KID("$"), LRD("L$"), NAD("N$"), NZD("$NZ"),
    SGD("S$"), SBD("SI$"), SRD("SRD"), TWD("NT$"), TTD("TT$"), TVD("TV$"), USD_ALT("US$"),
    ARS("Arg$"), CLP("Ch$"), COP("Col$"), CUP("Cu$"), DOP("RD$"), MXN("Mex$"), UYU("$U"),
    KRW("₩"), TRY("₺"), ILS("₪"), VND("₫"), UAH("₴"), PHP("₱"), THB("฿"), CENT("¢"),
    DEGREE("°"), SECTION("§"), COPYRIGHT("©"), REGISTERED("®");

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{([A-Za-z_]+)}");

    private final String symbol;

    POSSpecialCharacter(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    /** Replace every known {@code {NAME}} placeholder; unknown ones stay as they are. */
    public static String expand(String text) {
        if (text.indexOf('{') < 0) {
            return text;
        }
        Matcher m = PLACEHOLDER.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String replacement = m.group();
            try {
                replacement = valueOf(m.group(1).toUpperCase(Locale.ROOT)).symbol;
            } catch (IllegalArgumentException ignored) {
                // not a placeholder
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
