package de.neunziglabs.escpos;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Page mode: place content anywhere inside a rectangle and rotate the print
 * direction. Everything is buffered and printed at once.
 */
public final class POSPageMode implements POSComponent {
    private record Item(POSComponent component, int x, int y) {
    }

    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final POSPageDirection direction;
    private final List<Item> items = new ArrayList<>();

    /** Full paper width, {@code height} dots high. */
    public POSPageMode(int height) {
        this(0, 0, -1, height, POSPageDirection.LEFT_TO_RIGHT);
    }

    /** @param width area width in dots, -1 for the paper width */
    public POSPageMode(int x, int y, int width, int height, POSPageDirection direction) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.direction = direction;
    }

    /** Add a component at the current position. */
    public POSPageMode add(POSComponent component) {
        return add(component, -1, -1);
    }

    /** Add a component at (x, y) in dots; -1 keeps the current position. */
    public POSPageMode add(POSComponent component, int x, int y) {
        items.add(new Item(component, x, y));
        return this;
    }

    public POSPageMode text(String text, int x, int y) {
        return add(new POSText(text), x, y);
    }

    public POSPageMode text(String text, int x, int y, POSStyle style) {
        return add(new POSText(text, style), x, y);
    }

    @Override
    public void write(POSContext ctx, ByteArrayOutputStream out) {
        int w = width < 0 ? ctx.profile().widthDots() : width;
        out.writeBytes(POSCommand.pageMode());
        out.writeBytes(POSCommand.pageDirection(direction));
        out.writeBytes(POSCommand.pageArea(x, y, w, height));
        for (Item item : items) {
            if (item.x() >= 0) {
                out.writeBytes(POSCommand.absolutePosition(item.x()));
            }
            if (item.y() >= 0) {
                out.writeBytes(POSCommand.pageVerticalPosition(item.y()));
            }
            item.component().write(ctx, out);
        }
        out.writeBytes(POSCommand.printPage());
        out.writeBytes(POSCommand.standardMode());
    }
}
