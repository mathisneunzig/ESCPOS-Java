package de.neunziglabs.escpos;

import java.util.Objects;

/**
 * Immutable text style. Start from {@link #DEFAULT} (or {@link #builder()})
 * and chain the {@code with...} shortcuts:
 *
 * <pre>{@code POSStyle.DEFAULT.bold().size(2).align(POSTextAlignment.CENTER)}</pre>
 */
public record POSStyle(
    POSTextAlignment alignment,
    boolean isBold,
    POSUnderline underline,
    boolean isDoubleStrike,
    POSFont font,
    int width,
    int height,
    boolean isInverted,
    boolean isUpsideDown,
    boolean isRotated90,
    POSColor color,
    boolean isSmoothing,
    int characterSpacing,
    int lineSpacing
) {
    /** Printer defaults. {@code lineSpacing} -1 means the printer's default spacing. */
    public static final POSStyle DEFAULT = new POSStyle(POSTextAlignment.LEFT, false, POSUnderline.NONE, false, POSFont.A,
        1, 1, false, false, false, POSColor.BLACK, false, 0, -1);

    public POSStyle {
        Objects.requireNonNull(alignment, "alignment");
        Objects.requireNonNull(underline, "underline");
        Objects.requireNonNull(font, "font");
        Objects.requireNonNull(color, "color");
        POSCommand.check(width, 1, 8, "width");
        POSCommand.check(height, 1, 8, "height");
        POSCommand.check(characterSpacing, 0, 255, "character spacing");
        POSCommand.check(lineSpacing, -1, 255, "line spacing");
    }

    public static Builder builder() {
        return new Builder(DEFAULT);
    }

    public Builder toBuilder() {
        return new Builder(this);
    }

    public POSStyle align(POSTextAlignment a) { return toBuilder().alignment(a).build(); }
    public POSStyle center() { return align(POSTextAlignment.CENTER); }
    public POSStyle right() { return align(POSTextAlignment.RIGHT); }
    public POSStyle bold() { return toBuilder().bold(true).build(); }
    public POSStyle bold(boolean on) { return toBuilder().bold(on).build(); }
    public POSStyle underlined() { return toBuilder().underline(POSUnderline.SINGLE).build(); }
    public POSStyle underline(POSUnderline u) { return toBuilder().underline(u).build(); }
    public POSStyle doubleStrike() { return toBuilder().doubleStrike(true).build(); }
    public POSStyle font(POSFont f) { return toBuilder().font(f).build(); }
    public POSStyle size(int s) { return toBuilder().width(s).height(s).build(); }
    public POSStyle size(int w, int h) { return toBuilder().width(w).height(h).build(); }
    public POSStyle invert() { return toBuilder().inverted(true).build(); }
    public POSStyle upsideDown() { return toBuilder().upsideDown(true).build(); }
    public POSStyle rotate90() { return toBuilder().rotated90(true).build(); }
    public POSStyle red() { return toBuilder().color(POSColor.RED).build(); }

    /** Commands that change the printer from style {@code from} to this style. */
    public byte[] commandsFrom(POSStyle from) {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        if (alignment != from.alignment) out.writeBytes(POSCommand.align(alignment));
        if (font != from.font) out.writeBytes(POSCommand.font(font));
        if (isBold != from.isBold) out.writeBytes(POSCommand.bold(isBold));
        if (underline != from.underline) out.writeBytes(POSCommand.underline(underline));
        if (isDoubleStrike != from.isDoubleStrike) out.writeBytes(POSCommand.doubleStrike(isDoubleStrike));
        if (width != from.width || height != from.height) out.writeBytes(POSCommand.size(width, height));
        if (isInverted != from.isInverted) out.writeBytes(POSCommand.invert(isInverted));
        if (isUpsideDown != from.isUpsideDown) out.writeBytes(POSCommand.upsideDown(isUpsideDown));
        if (isRotated90 != from.isRotated90) out.writeBytes(POSCommand.rotate90(isRotated90));
        if (color != from.color) out.writeBytes(POSCommand.color(color));
        if (isSmoothing != from.isSmoothing) out.writeBytes(POSCommand.smoothing(isSmoothing));
        if (characterSpacing != from.characterSpacing) out.writeBytes(POSCommand.characterSpacing(characterSpacing));
        if (lineSpacing != from.lineSpacing) {
            out.writeBytes(lineSpacing < 0 ? POSCommand.defaultLineSpacing() : POSCommand.lineSpacing(lineSpacing));
        }
        return out.toByteArray();
    }

    /** Build a style from version 1 {@link POSPrintStyle} flags. */
    public static POSStyle fromPrintStyles(POSTextAlignment alignment, Iterable<POSPrintStyle> styles) {
        Builder b = builder().alignment(alignment);
        for (POSPrintStyle s : styles) {
            switch (s) {
                case FONT_B -> b.font(POSFont.B);
                case BOLD -> b.bold(true);
                case DOUBLE_HEIGHT -> b.height(2);
                case DOUBLE_WIDTH -> b.width(2);
                case UNDERLINE -> b.underline(POSUnderline.SINGLE);
                case NONE -> b = builder().alignment(alignment);
            }
        }
        return b.build();
    }

    /** Mutable builder for {@link POSStyle}. */
    public static final class Builder {
        private POSTextAlignment alignment;
        private boolean bold;
        private POSUnderline underline;
        private boolean doubleStrike;
        private POSFont font;
        private int width;
        private int height;
        private boolean inverted;
        private boolean upsideDown;
        private boolean rotated90;
        private POSColor color;
        private boolean smoothing;
        private int characterSpacing;
        private int lineSpacing;

        private Builder(POSStyle s) {
            alignment = s.alignment; bold = s.isBold; underline = s.underline; doubleStrike = s.isDoubleStrike;
            font = s.font; width = s.width; height = s.height; inverted = s.isInverted; upsideDown = s.isUpsideDown;
            rotated90 = s.isRotated90; color = s.color; smoothing = s.isSmoothing;
            characterSpacing = s.characterSpacing; lineSpacing = s.lineSpacing;
        }

        public Builder alignment(POSTextAlignment v) { alignment = v; return this; }
        public Builder bold(boolean v) { bold = v; return this; }
        public Builder underline(POSUnderline v) { underline = v; return this; }
        public Builder doubleStrike(boolean v) { doubleStrike = v; return this; }
        public Builder font(POSFont v) { font = v; return this; }
        public Builder width(int v) { width = v; return this; }
        public Builder height(int v) { height = v; return this; }
        public Builder size(int v) { width = v; height = v; return this; }
        public Builder inverted(boolean v) { inverted = v; return this; }
        public Builder upsideDown(boolean v) { upsideDown = v; return this; }
        public Builder rotated90(boolean v) { rotated90 = v; return this; }
        public Builder color(POSColor v) { color = v; return this; }
        public Builder smoothing(boolean v) { smoothing = v; return this; }
        public Builder characterSpacing(int v) { characterSpacing = v; return this; }
        public Builder lineSpacing(int v) { lineSpacing = v; return this; }

        public POSStyle build() {
            return new POSStyle(alignment, bold, underline, doubleStrike, font, width, height, inverted, upsideDown,
                rotated90, color, smoothing, characterSpacing, lineSpacing);
        }
    }
}
