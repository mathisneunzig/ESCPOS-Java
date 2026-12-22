package de.neunziglabs.escpos;

import de.neunziglabs.escpos.preset.Address;
import de.neunziglabs.escpos.preset.POSAddressFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Address builder from version 1. New code can use
 * {@link de.neunziglabs.escpos.preset.AddressLabelPreset}, which adds a sender
 * line and a tracking barcode.
 */
public class POSAddress extends POSDocument {
    private POSAddress() {
    }

    public static class Builder {
        private final POSAddress address = new POSAddress();
        private final Address.Builder fields = Address.builder();
        private POSAddressFormat format = POSAddressFormat.EU;
        private POSTextAlignment alignment = POSTextAlignment.LEFT;
        private POSPrintStyle[] styles = new POSPrintStyle[0];
        private final List<String> before = new ArrayList<>();
        private final List<String> after = new ArrayList<>();

        public Builder setType(POSAddressType type) { format = type.getFormat(); return this; }
        public Builder setFormat(POSAddressFormat format) { this.format = format; return this; }
        public Builder setAlignment(POSTextAlignment alignment) { this.alignment = alignment; return this; }
        public Builder setStyle(POSPrintStyle... styles) { this.styles = styles == null ? new POSPrintStyle[0] : styles; return this; }
        public Builder setRecipientName(String v) { fields.name(v); return this; }
        public Builder setCompany(String v) { fields.company(v); return this; }
        public Builder setStreet(String v) { fields.street(v); return this; }
        public Builder setHouseNumber(String v) { fields.houseNumber(v); return this; }
        public Builder setBuilding(String v) { fields.building(v); return this; }
        public Builder setAdditionalLine(String v) { fields.additional(v); return this; }
        public Builder setPostalCode(String v) { fields.postalCode(v); return this; }
        public Builder setCity(String v) { fields.city(v); return this; }
        public Builder setRegion(String v) { fields.region(v); return this; }
        public Builder setCountry(String v) { fields.country(v); return this; }
        public Builder setPrefecture(String v) { fields.prefecture(v); return this; }
        public Builder setDistrict(String v) { fields.district(v); return this; }
        public Builder setLocality(String v) { fields.locality(v); return this; }

        public Builder addLineBefore(String line) {
            if (line != null && !line.isBlank()) {
                before.add(line);
            }
            return this;
        }

        public Builder addLineAfter(String line) {
            if (line != null && !line.isBlank()) {
                after.add(line);
            }
            return this;
        }

        public Builder addComponent(POSComponent component) { address.add(component); return this; }
        public Builder addFeed() { address.feed(); return this; }
        public Builder addFeed(int count) { address.feed(count); return this; }

        /** The address lines in print order. */
        public List<String> lines() {
            List<String> out = new ArrayList<>(before);
            out.addAll(format.lines(fields.build()));
            out.addAll(after);
            return out;
        }

        public POSAddress build() {
            POSStyle style = POSStyle.fromPrintStyles(alignment, List.of(styles));
            for (String line : lines()) {
                address.add(new POSText(line, style));
            }
            address.feed(5);
            return address;
        }
    }
}
