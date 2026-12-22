package de.neunziglabs.escpos.preset;

/** A postal address. Every field is optional. */
public record Address(String name, String company, String street, String houseNumber, String building, String additional,
                      String postalCode, String city, String region, String prefecture, String district, String locality,
                      String country) {

    public static Builder builder() {
        return new Builder();
    }

    /** Builder for {@link Address}. */
    public static final class Builder {
        private String name;
        private String company;
        private String street;
        private String houseNumber;
        private String building;
        private String additional;
        private String postalCode;
        private String city;
        private String region;
        private String prefecture;
        private String district;
        private String locality;
        private String country;

        public Builder name(String v) { name = v; return this; }
        public Builder company(String v) { company = v; return this; }
        public Builder street(String v) { street = v; return this; }
        public Builder houseNumber(String v) { houseNumber = v; return this; }
        public Builder building(String v) { building = v; return this; }
        public Builder additional(String v) { additional = v; return this; }
        public Builder postalCode(String v) { postalCode = v; return this; }
        public Builder city(String v) { city = v; return this; }
        public Builder region(String v) { region = v; return this; }
        public Builder prefecture(String v) { prefecture = v; return this; }
        public Builder district(String v) { district = v; return this; }
        public Builder locality(String v) { locality = v; return this; }
        public Builder country(String v) { country = v; return this; }

        public Address build() {
            return new Address(name, company, street, houseNumber, building, additional, postalCode, city, region,
                prefecture, district, locality, country);
        }
    }
}
