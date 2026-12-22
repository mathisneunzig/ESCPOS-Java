package de.neunziglabs.escpos.preset;

import de.neunziglabs.escpos.POSDocument;
import de.neunziglabs.escpos.POSEncoder;
import de.neunziglabs.escpos.POSFont;
import de.neunziglabs.escpos.POSStyle;
import de.neunziglabs.escpos.POSTable;
import de.neunziglabs.escpos.POSTable.Column;
import de.neunziglabs.escpos.POSTextAlignment;
import de.neunziglabs.escpos.POSUnderline;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;

/**
 * A titled list: shopping list, to-do list, packing list... Items can be
 * nested, checked, carry a right-aligned value (e.g. a quantity) and be
 * grouped into sections.
 */
public class ListPreset extends POSPreset<ListPreset> {
    /** How list items are marked. */
    public enum Style { BULLET, NUMBERED, CHECKBOX, DASH, PLAIN }

    private record Entry(String text, boolean checked, int level, String value, boolean bold, String section) {
    }

    private final Style style;
    private String title;
    private String subtitle;
    private boolean showDate;
    private final List<Entry> entries = new ArrayList<>();
    private final List<String> footer = new ArrayList<>();

    public ListPreset() {
        this(Style.BULLET);
    }

    public ListPreset(Style style) {
        this.style = style;
    }

    public ListPreset title(String title) {
        this.title = title;
        return this;
    }

    public ListPreset title(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
        return this;
    }

    /** Print the current date and time under the title. */
    public ListPreset date() {
        showDate = true;
        return this;
    }

    /** Start a new section; numbering restarts. */
    public ListPreset section(String name) {
        entries.add(new Entry(null, false, 0, null, false, name));
        return this;
    }

    public ListPreset item(String text) {
        return item(text, false, 0, null);
    }

    public ListPreset items(String... texts) {
        for (String t : texts) {
            item(t);
        }
        return this;
    }

    public ListPreset checkedItem(String text) {
        return item(text, true, 0, null);
    }

    /** Item with a right-aligned value, e.g. ("Apples", "6"). */
    public ListPreset item(String text, String value) {
        return item(text, false, 0, value);
    }

    public ListPreset subItem(String text) {
        return item(text, false, 1, null);
    }

    public ListPreset item(String text, boolean checked, int level, String value) {
        entries.add(new Entry(text, checked, level, value, false, null));
        return this;
    }

    public ListPreset footer(String... lines) {
        footer.addAll(List.of(lines));
        return this;
    }

    private String marker(Entry e, int number) {
        return switch (style) {
            case NUMBERED -> number + ".";
            case CHECKBOX -> e.checked() ? "[x]" : "[ ]";
            case DASH -> "-";
            case PLAIN -> "";
            case BULLET -> e.level() % 2 == 1 ? "o" : "*";
        };
    }

    @Override
    public POSDocument build() {
        POSDocument doc = newDocument();
        if (title != null) {
            doc.heading(title);
        }
        if (subtitle != null) {
            doc.text(subtitle, POSStyle.DEFAULT.center());
        }
        if (showDate) {
            doc.text(LocalDateTime.now().format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)), POSStyle.DEFAULT.center().font(POSFont.B));
        }
        if (title != null || subtitle != null || showDate) {
            doc.separator();
        }
        List<Integer> counters = new ArrayList<>();
        for (Entry e : entries) {
            if (e.section() != null) {
                counters.clear();
                doc.feed().text(e.section(), POSStyle.DEFAULT.bold().underline(POSUnderline.SINGLE));
                continue;
            }
            while (counters.size() > e.level() + 1) {
                counters.remove(counters.size() - 1);
            }
            while (counters.size() < e.level() + 1) {
                counters.add(0);
            }
            counters.set(e.level(), counters.get(e.level()) + 1);
            String m = marker(e, counters.get(e.level()));
            String prefix = "  ".repeat(e.level()) + m + (m.isEmpty() ? "" : " ");
            POSTable row;
            if (e.value() != null) {
                row = new POSTable(Column.fixed(Math.max(1, prefix.length())), Column.flex(),
                    Column.fixed(POSEncoder.width(e.value()) + 1, POSTextAlignment.RIGHT)).addRow(prefix, e.text(), e.value());
            } else {
                row = new POSTable(Column.fixed(Math.max(1, prefix.length())), Column.flex()).addRow(prefix, e.text());
            }
            doc.table(row.gap(0).style(POSStyle.DEFAULT.bold(e.bold())));
        }
        if (!footer.isEmpty()) {
            doc.separator();
            for (String line : footer) {
                doc.paragraph(line, POSStyle.DEFAULT.center());
            }
        }
        return finish(doc);
    }
}
