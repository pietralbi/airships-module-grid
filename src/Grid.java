package com.zarkonnen.airships;

import java.util.*;

public final class Grid implements ScrollBar.ScrollElementAdapter<List<Object>> {
    private final int columns;
    private final ScrollBar.ScrollElementAdapter<Object> nativeRows;
    private static final ThreadLocal<Grid> ACTIVE = new ThreadLocal<>();
    private int tileHeight, line, gap;
    private String cost, label;
    private boolean selected;

    Grid(int columns, ScrollBar.ScrollElementAdapter<Object> nativeRows) {
        this.columns = columns;
        this.nativeRows = nativeRows;
    }

    public static void render(ScrollBar bar, MyDraw d, int x, int y, int w, int h,
                              List<Object> items, ScrollBar.ScrollElementAdapter<Object> mode) {
        if (mode == EditMode.MODULES && items != null) {
            int scale = AirshipGame.instance.currentGUIScale == GUIScale.LARGE ? 2 : 1;
            int gap = 14*scale;
            int available = w - ScrollBar.SCROLL_BAR_W - 2*MyDraw.PANEL_INSET;
            int controls = 4*MyDraw.ICON_BUTTON_SZ+3*MyDraw.BUTTON_SPACING;
            int count = Math.max(1, (available+gap)/Math.max(220*scale, 70*scale+controls+gap));
            if (PAYLOAD != null && Boolean.getBoolean("airships.grid.labelsReady")) {
                Grid grid = new Grid(count, mode);
                grid.gap = gap;
                grid.line = (int)Math.ceil(d.textSize("Ag", AGame.FOUNT).y)+2;
                List<List<Object>> rows = pack(items, count, Grid::module);
                bar.draw(d, x, y, w, h, rows, grid);
                return;
            }
        }
        bar.draw(d, x, y, w, h, items, mode);
    }

    public static int extent(int spriteHeight) {
        Grid g = ACTIVE.get();
        return g == null ? spriteHeight + MyDraw.SCROLL_EL_SPACING + 4 : g.tileHeight;
    }

    public static int buttonInset(MyDraw d) {
        return ACTIVE.get() == null ? (int)d.textSize("$1000", AGame.FOUNT).x : 0;
    }

    public static String price(String price) {
        Grid g = ACTIVE.get();
        if (g == null) return price;
        g.cost = price;
        return "";
    }

    public static String fit(MyDraw d, String name, int budget, boolean selected) {
        Grid g = ACTIVE.get();
        if (g != null) {
            g.label = name;
            g.selected = selected;
            return "";
        }
        return fitLabel(name, budget, s -> d.textSize(s, AGame.FOUNT).x);
    }

    static String fitLabel(String name, int budget, java.util.function.ToDoubleFunction<String> width) {
        if (budget <= 0 || name.isEmpty()) return "";
        if (width.applyAsDouble(name) <= budget) return name;
        if (width.applyAsDouble("...") > budget) return "";
        for (int end = name.length(); end > 0;) {
            end = name.offsetByCodePoints(end, -1);
            String candidate = name.substring(0, end) + "...";
            if (width.applyAsDouble(candidate) <= budget) return candidate;
        }
        return "";
    }

    private static final java.lang.reflect.Field PAYLOAD = payload();
    private static java.lang.reflect.Field payload() {
        try {
            return Class.forName("com.zarkonnen.airships.EditMode$Entry").getField("o");
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    static boolean module(Object item) {
        try {
            return PAYLOAD != null && PAYLOAD.getDeclaringClass().isInstance(item)
                && PAYLOAD.get(item) instanceof ModuleType;
        } catch (IllegalAccessException e) {
            return false;
        }
    }

    static List<List<Object>> pack(List<Object> items, int columns, java.util.function.Predicate<Object> isModule) {
        List<List<Object>> rows = new ArrayList<>();
        for (int i=0; i<items.size();) {
            int start = i++;
            if (isModule.test(items.get(start))) {
                while (i<items.size() && i-start<columns && isModule.test(items.get(i))) i++;
            }
            rows.add(items.subList(start, i));
        }
        return rows;
    }

    private int width(List<Object> row, int w) {
        return module(row.get(0)) ? (w+gap)/columns-gap : w;
    }

    public int getHeight(List<Object> row, MyDraw d, int w) {
        int height = 0;
        int cell = width(row, w);
        for (Object item : row) height = Math.max(height, nativeRows.getHeight(item, d, cell));
        if (!module(row.get(0))) return height;
        // External artwork can extend past the module footprint.
        int art = Math.max(height+gap, MyDraw.ICON_BUTTON_SZ+6);
        return art + lines(row,d,cell)*line + 8;
    }

    private int lines(List<Object> row, MyDraw d, int cell) {
        double reserve = d.textSize("$99999", AGame.FOUNT).x+gap;
        for (Object item : row) {
            try {
                ModuleType type = (ModuleType)PAYLOAD.get(item);
                if (d.textSize(type.getName(), AGame.FOUNT).x+reserve>cell) return 2;
            } catch (IllegalAccessException e) {
                return 2;
            }
        }
        return 1;
    }

    public void draw(List<Object> row, MyDraw d, int x, int y, int w) {
        int cell = width(row, w);
        if (!module(row.get(0))) {
            nativeRows.draw(row.get(0),d,x,y,w);
            return;
        }
        tileHeight = getHeight(row,d,w)-8;
        int lines = lines(row,d,cell);
        for (Object item : row) {
            label = cost = "";
            ACTIVE.set(this);
            try {
                nativeRows.draw(item, d, x, y, cell);
            } finally {
                ACTIVE.remove();
            }
            int baseline = y+tileHeight-lines*line;
            java.util.function.ToDoubleFunction<String> measure = s -> d.textSize(s, AGame.FOUNT).x;
            int priceWidth = (int)Math.ceil(measure.applyAsDouble(cost));
            int budget = cell-priceWidth-gap;
            String color = selected ? MyDraw.SELECTED_C : "";
            String first = label;
            if (lines == 1) {
                first = fitLabel(label,budget,measure);
            } else if (measure.applyAsDouble(label) > budget) {
                int split = label.length();
                while (split>0 && measure.applyAsDouble(label.substring(0,split))>budget)
                    split = label.offsetByCodePoints(split,-1);
                int space = label.lastIndexOf(' ',split);
                if (space>0 && measure.applyAsDouble(label.substring(space+1))<=cell) split=space;
                first = label.substring(0,split);
                d.text(color+fitLabel(label.substring(split).trim(), cell, measure),AGame.FOUNT,x,baseline+line);
            }
            d.text(color+first,AGame.FOUNT,x,baseline);
            d.text(cost,AGame.FOUNT,x+cell-priceWidth,baseline);
            x += cell+gap;
        }
    }
}
