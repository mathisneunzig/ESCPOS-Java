package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Styled text followed by a line feed. {@code {EUR}}-style placeholders are
 * expanded. With {@code wrap} the text is word-wrapped to the paper width.
 */
public final class POSText implements POSComponent {
    private final String text;
    private final POSStyle style;
    private final boolean newline;
    private final boolean wrap;

    public POSText(String text) {
        this(text, POSStyle.DEFAULT);
    }

    public POSText(String text, POSStyle style) {
        this(text, style, true, false);
    }

    public POSText(String text, POSStyle style, boolean newline, boolean wrap) {
        this.text = Objects.requireNonNull(text, "text");
        this.style = Objects.requireNonNull(style, "style");
        this.newline = newline;
        this.wrap = wrap;
    }

    public String getText() { return text; }

    public POSStyle getStyle() { return style; }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        String printable = ctx.encoder().normalize(POSSpecialCharacter.expand(text));
        if (wrap) {
            printable = String.join("\n", POSTextLayout.wrap(printable, ctx.profile().columns(style)));
        }
        out.writeBytes(style.commandsFrom(POSStyle.DEFAULT));
        out.writeBytes(ctx.encoder().encode(printable));
        if (newline) {
            out.write(POSCommand.LF);
        }
        out.writeBytes(POSStyle.DEFAULT.commandsFrom(style));
    }

    /** Builder kept from version 1, extended with the new options. */
    public static class Builder {
        private final String text;
        private final List<POSPrintStyle> legacyStyles = new ArrayList<>();
        private POSStyle style;
        private POSTextAlignment alignment = POSTextAlignment.LEFT;
        private boolean newline = true;
        private boolean wrap;

        public Builder(String text) {
            this.text = text;
        }

        /** Version 1 style flags. */
        public Builder setStyle(POSPrintStyle... styles) {
            legacyStyles.addAll(List.of(styles));
            return this;
        }

        public Builder setStyle(POSStyle style) {
            this.style = style;
            return this;
        }

        public Builder setAlignment(POSTextAlignment alignment) {
            this.alignment = alignment;
            return this;
        }

        public Builder setNewline(boolean newline) {
            this.newline = newline;
            return this;
        }

        public Builder setWrap(boolean wrap) {
            this.wrap = wrap;
            return this;
        }

        public POSText build() {
            POSStyle s = style != null ? style.align(alignment == POSTextAlignment.LEFT ? style.alignment() : alignment)
                : POSStyle.fromPrintStyles(alignment, legacyStyles);
            return new POSText(text, s, newline, wrap);
        }
    }
}
