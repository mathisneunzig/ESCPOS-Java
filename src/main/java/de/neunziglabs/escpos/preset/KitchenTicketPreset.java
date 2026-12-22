package de.neunziglabs.escpos.preset;

import de.neunziglabs.escpos.POSDocument;
import de.neunziglabs.escpos.POSStyle;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Large, easy-to-read order ticket for kitchens and bars. Beeps twice by default. */
public class KitchenTicketPreset extends POSPreset<KitchenTicketPreset> {
    private record Entry(int quantity, String name, List<String> modifiers, String note, String course) {
    }

    private String orderNumber;
    private final List<String[]> info = new ArrayList<>();
    private final List<Entry> entries = new ArrayList<>();
    private String note;

    public KitchenTicketPreset() {
        beepTimes = 2;
    }

    public KitchenTicketPreset order(String number) {
        this.orderNumber = number;
        return this;
    }

    public KitchenTicketPreset table(String table) {
        info.add(new String[] {"Table", table});
        return this;
    }

    public KitchenTicketPreset server(String server) {
        info.add(new String[] {"Server", server});
        return this;
    }

    public KitchenTicketPreset type(String type) {
        info.add(new String[] {"Type", type});
        return this;
    }

    public KitchenTicketPreset time(LocalTime time) {
        info.add(new String[] {"Time", time.format(DateTimeFormatter.ofPattern("HH:mm"))});
        return this;
    }

    public KitchenTicketPreset info(String label, String value) {
        info.add(new String[] {label, value});
        return this;
    }

    public KitchenTicketPreset item(int quantity, String name, String... modifiers) {
        return item(quantity, name, List.of(modifiers), null, null);
    }

    public KitchenTicketPreset item(int quantity, String name, List<String> modifiers, String note, String course) {
        entries.add(new Entry(quantity, name, List.copyOf(modifiers), note, course));
        return this;
    }

    public KitchenTicketPreset note(String note) {
        this.note = note;
        return this;
    }

    @Override
    public POSDocument build() {
        POSDocument doc = newDocument();
        if (orderNumber != null) {
            doc.text("#" + orderNumber, POSStyle.DEFAULT.center().bold().size(3).invert());
        }
        for (String[] i : info) {
            doc.keyValue(i[0], i[1], POSStyle.DEFAULT.bold());
        }
        doc.separator("=");
        String course = null;
        for (Entry e : entries) {
            if (e.course() != null && !e.course().equals(course)) {
                course = e.course();
                doc.text("-- " + course + " --", POSStyle.DEFAULT.center().bold());
            }
            doc.paragraph(e.quantity() + " x " + e.name(), POSStyle.DEFAULT.bold().size(1, 2));
            for (String m : e.modifiers()) {
                doc.paragraph("   + " + m, POSStyle.DEFAULT.size(1, 2));
            }
            if (e.note() != null) {
                doc.paragraph("   ! " + e.note(), POSStyle.DEFAULT.invert());
            }
        }
        if (note != null) {
            doc.separator();
            doc.paragraph(note, POSStyle.DEFAULT.bold());
        }
        return finish(doc);
    }
}
