package de.neunziglabs.escpos;

import java.util.Locale;

/**
 * Simple receipt builder from version 1. For full receipts with taxes and
 * payments use {@link de.neunziglabs.escpos.preset.ReceiptPreset}.
 */
public class POSReceipt extends POSDocument {
    private POSReceipt() {
    }

    public static class Builder {
        private final POSReceipt receipt = new POSReceipt();

        public Builder setTitle(String title) {
            receipt.addComponent(new POSText(title, POSStyle.DEFAULT.bold().size(1, 2).center()), 0);
            return this;
        }

        public Builder addItem(String itemName, double price) {
            receipt.add(new POSText(String.format(Locale.US, "%-20s %10.2f", itemName, price)));
            return this;
        }

        public Builder addItemStyled(String itemName, double price, POSPrintStyle... styles) {
            receipt.add(new POSText.Builder(String.format(Locale.US, "%-20s %10.2f", itemName, price)).setStyle(styles).build());
            return this;
        }

        public Builder setFooter(String footer) {
            receipt.add(new POSText(footer, POSStyle.DEFAULT.center().underlined()));
            receipt.feed(2);
            return this;
        }

        public Builder addComponent(POSComponent component) {
            receipt.add(component);
            return this;
        }

        public Builder addFeed() {
            receipt.feed();
            return this;
        }

        public Builder addFeed(int count) {
            receipt.feed(count);
            return this;
        }

        public POSReceipt build() {
            receipt.feed(3);
            return receipt;
        }
    }
}
