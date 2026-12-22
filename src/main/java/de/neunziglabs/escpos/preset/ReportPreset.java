package de.neunziglabs.escpos.preset;

import de.neunziglabs.escpos.POSDocument;
import de.neunziglabs.escpos.POSFont;
import de.neunziglabs.escpos.POSKeyValue;
import de.neunziglabs.escpos.POSStyle;
import de.neunziglabs.escpos.POSTable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Key/value report with sections and tables, e.g. an end-of-day (Z) report. */
public class ReportPreset extends POSPreset<ReportPreset> {
    private String title;
    private final List<String[]> info = new ArrayList<>();
    private final List<Consumer<POSDocument>> blocks = new ArrayList<>();

    public ReportPreset title(String title) {
        this.title = title;
        return this;
    }

    /** Small label/value line under the title. */
    public ReportPreset info(String label, String value) {
        info.add(new String[] {label, value});
        return this;
    }

    public ReportPreset section(String name) {
        blocks.add(doc -> doc.feed().text(name.toUpperCase(Locale.ROOT), POSStyle.DEFAULT.bold()).separator());
        return this;
    }

    public ReportPreset row(String label, String value) {
        blocks.add(doc -> doc.add(new POSKeyValue(label, value, POSStyle.DEFAULT, ".")));
        return this;
    }

    public ReportPreset boldRow(String label, String value) {
        blocks.add(doc -> doc.add(new POSKeyValue(label, value, POSStyle.DEFAULT.bold(), ".")));
        return this;
    }

    public ReportPreset table(POSTable table) {
        blocks.add(doc -> doc.table(table));
        return this;
    }

    @Override
    public POSDocument build() {
        POSDocument doc = newDocument();
        if (title != null) {
            doc.heading(title);
        }
        for (String[] i : info) {
            doc.keyValue(i[0], i[1], POSStyle.DEFAULT.font(POSFont.B));
        }
        doc.separator("=");
        blocks.forEach(b -> b.accept(doc));
        return finish(doc);
    }
}
