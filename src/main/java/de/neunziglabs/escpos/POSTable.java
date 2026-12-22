package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * Text in columns. Each column has a width in characters (a value below 1 is
 * a fraction of the line, 0 shares the remaining space) and an alignment.
 * Cells that are too long wrap inside their column.
 */
public final class POSTable implements POSComponent {
    /** Column definition. */
    public record Column(double width, POSTextAlignment alignment) {
        public static Column fixed(int chars) { return new Column(chars, POSTextAlignment.LEFT); }
        public static Column fixed(int chars, POSTextAlignment a) { return new Column(chars, a); }
        public static Column fraction(double f) { return new Column(f, POSTextAlignment.LEFT); }
        public static Column fraction(double f, POSTextAlignment a) { return new Column(f, a); }
        public static Column flex() { return new Column(0, POSTextAlignment.LEFT); }
        public static Column flex(POSTextAlignment a) { return new Column(0, a); }
    }

    private final List<Column> columns;
    private final List<List<String>> rows = new ArrayList<>();
    private List<String> header;
    private POSStyle style = POSStyle.DEFAULT;
    private POSStyle headerStyle = POSStyle.DEFAULT.bold();
    private String separator;
    private int gap = 1;

    public POSTable(Column... columns) {
        this(Arrays.asList(columns));
    }

    public POSTable(List<Column> columns) {
        if (columns.isEmpty()) {
            throw new IllegalArgumentException("A table needs at least one column");
        }
        this.columns = List.copyOf(columns);
    }

    public POSTable addRow(String... cells) {
        rows.add(Arrays.asList(cells));
        return this;
    }

    public POSTable addRows(List<List<String>> newRows) {
        rows.addAll(newRows);
        return this;
    }

    public POSTable header(String... cells) {
        header = Arrays.asList(cells);
        return this;
    }

    /** Print a separator line made of {@code pattern} under the header. */
    public POSTable headerSeparator(String pattern) {
        separator = pattern;
        return this;
    }

    public POSTable style(POSStyle s) {
        style = s.align(POSTextAlignment.LEFT);
        return this;
    }

    public POSTable headerStyle(POSStyle s) {
        headerStyle = s.align(POSTextAlignment.LEFT);
        return this;
    }

    /** Spaces between columns (default 1). */
    public POSTable gap(int g) {
        gap = Math.max(0, g);
        return this;
    }

    /** Column widths in characters for a line of {@code total} characters. */
    public int[] resolveWidths(int total) {
        int avail = total - gap * (columns.size() - 1);
        int[] widths = new int[columns.size()];
        int fixed = 0;
        int flex = 0;
        for (int i = 0; i < widths.length; i++) {
            double w = columns.get(i).width();
            if (w <= 0) {
                widths[i] = -1;
                flex++;
            } else {
                widths[i] = w < 1 ? (int) Math.floor(w * avail) : (int) w;
                fixed += widths[i];
            }
        }
        int rest = Math.max(0, avail - fixed);
        int remainder = flex > 0 ? rest % flex : 0;
        for (int i = 0; i < widths.length; i++) {
            if (widths[i] < 0) {
                widths[i] = rest / flex + (remainder-- > 0 ? 1 : 0);
            }
        }
        return widths;
    }

    /** The rendered lines for a total width, without commands. */
    public List<String> renderRow(List<String> cells, int total, UnaryOperator<String> normalize) {
        int[] widths = resolveWidths(total);
        List<List<String>> wrapped = new ArrayList<>();
        int height = 0;
        for (int i = 0; i < columns.size(); i++) {
            String cell = i < cells.size() && cells.get(i) != null ? cells.get(i) : "";
            List<String> lines = POSTextLayout.wrap(normalize.apply(POSSpecialCharacter.expand(cell)), widths[i]);
            wrapped.add(lines);
            height = Math.max(height, lines.size());
        }
        List<String> out = new ArrayList<>();
        for (int l = 0; l < height; l++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < columns.size(); i++) {
                if (i > 0) {
                    sb.append(" ".repeat(gap));
                }
                List<String> lines = wrapped.get(i);
                sb.append(POSTextLayout.fit(l < lines.size() ? lines.get(l) : "", widths[i], columns.get(i).alignment()));
            }
            out.add(sb.toString().stripTrailing());
        }
        return out;
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        int total = ctx.profile().columns(style);
        UnaryOperator<String> normalize = ctx.encoder()::normalize;
        if (header != null) {
            for (String line : renderRow(header, total, normalize)) {
                new POSText(line, headerStyle).write(ctx, out);
            }
            if (separator != null) {
                new POSSeparator(separator, style).write(ctx, out);
            }
        }
        for (List<String> row : rows) {
            for (String line : renderRow(row, total, normalize)) {
                new POSText(line, style).write(ctx, out);
            }
        }
    }
}
