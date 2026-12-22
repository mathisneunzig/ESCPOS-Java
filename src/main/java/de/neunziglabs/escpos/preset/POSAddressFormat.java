package de.neunziglabs.escpos.preset;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/** Turns an address into printed lines in the order a country expects. */
@FunctionalInterface
public interface POSAddressFormat {
    List<String> lines(Address a);

    /** Continental Europe: street + number, postal code + city. */
    POSAddressFormat EU = a -> clean(a.company(), a.name(), a.additional(), join(a.street(), a.houseNumber()), a.building(),
        join(a.postalCode(), a.city()), a.region(), a.country());

    /** United Kingdom: number + street, post town in capitals, postcode on its own line. */
    POSAddressFormat UK = a -> clean(a.company(), a.name(), a.additional(), a.building(), join(a.houseNumber(), a.street()),
        a.locality(), upper(a.city()), a.region(), upper(a.postalCode()), a.country());

    /** United States: number + street, "City, ST  ZIP". */
    POSAddressFormat US = a -> {
        String cityLine = (nz(a.city()) + (a.city() != null && a.region() != null ? ", " : "") + nz(a.region())
            + (a.postalCode() != null ? "  " + a.postalCode() : "")).trim();
        return clean(a.name(), a.company(), a.additional(), join(a.houseNumber(), a.street()), a.building(), cityLine, a.country());
    };

    /** Japan: postal code first, from prefecture down to the recipient. */
    POSAddressFormat JAPAN = a -> clean(a.postalCode() == null ? null : "〒" + a.postalCode(),
        join(a.prefecture() != null ? a.prefecture() : a.region(), a.city(), a.district()),
        join(a.locality(), a.street(), a.houseNumber()), a.building(), a.company(),
        a.name() == null ? null : a.name() + " 様", a.country());

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static String upper(String s) {
        return s == null ? null : s.toUpperCase(Locale.ROOT);
    }

    static String join(String... parts) {
        String s = Arrays.stream(parts).filter(Objects::nonNull).map(String::trim).filter(p -> !p.isEmpty())
            .collect(Collectors.joining(" "));
        return s.isEmpty() ? null : s;
    }

    static List<String> clean(String... lines) {
        List<String> out = new ArrayList<>();
        for (String l : lines) {
            if (l != null && !l.isBlank()) {
                out.add(l.trim());
            }
        }
        return out;
    }
}
