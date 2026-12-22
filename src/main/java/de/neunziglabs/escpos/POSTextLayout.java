package de.neunziglabs.escpos;

import java.util.ArrayList;
import java.util.List;

/** Helpers for laying out monospaced text. */
public final class POSTextLayout {
    private POSTextLayout() {
    }

    /** Word-wrap {@code text} to {@code width} columns; words longer than a line are split. */
    public static List<String> wrap(String text, int width) {
        List<String> lines = new ArrayList<>();
        if (width <= 0) {
            lines.add(text);
            return lines;
        }
        for (String paragraph : text.split("\n", -1)) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split("(?<=\\s)(?=\\S)|(?<=\\S)(?=\\s)")) {
                if (word.isEmpty()) {
                    continue;
                }
                if (POSEncoder.width(line + word) <= width) {
                    line.append(word);
                    continue;
                }
                if (!line.toString().isBlank()) {
                    lines.add(line.toString().stripTrailing());
                }
                line.setLength(0);
                if (!word.isBlank()) {
                    line.append(word);
                }
                while (POSEncoder.width(line.toString()) > width) {
                    int cut = cutIndex(line.toString(), width);
                    lines.add(line.substring(0, cut));
                    line.delete(0, cut);
                }
            }
            lines.add(line.toString().stripTrailing());
        }
        return lines;
    }

    private static int cutIndex(String s, int width) {
        int cols = 0;
        int i = 0;
        while (i < s.length()) {
            int cp = s.codePointAt(i);
            int w = POSEncoder.isWide(cp) ? 2 : 1;
            if (cols + w > width) {
                break;
            }
            cols += w;
            i += Character.charCount(cp);
        }
        return Math.max(i, Character.charCount(s.codePointAt(0)));
    }

    /** Pad or truncate {@code text} to exactly {@code width} columns. */
    public static String fit(String text, int width, POSTextAlignment alignment) {
        int w = POSEncoder.width(text);
        if (w > width) {
            return text.substring(0, cutIndex(text, width));
        }
        int gap = width - w;
        return switch (alignment) {
            case RIGHT -> " ".repeat(gap) + text;
            case CENTER -> " ".repeat(gap / 2) + text + " ".repeat(gap - gap / 2);
            default -> text + " ".repeat(gap);
        };
    }
}
