package com.zarkonnen.airships;

import java.util.*;

public final class Grid implements ScrollBar.ScrollElementAdapter<List<Object>> {
    private final int columns;
    private final ScrollBar.ScrollElementAdapter<Object> nativeRows;

    Grid(int columns, ScrollBar.ScrollElementAdapter<Object> nativeRows) {
        this.columns = columns;
        this.nativeRows = nativeRows;
    }

    public static void render(ScrollBar bar, MyDraw d, int x, int y, int w, int h,
                              List<Object> items, ScrollBar.ScrollElementAdapter<Object> mode) {
        if (mode == EditMode.MODULES && items != null) {
            int scale = AirshipGame.instance.currentGUIScale == GUIScale.LARGE ? 2 : 1;
            int count = (w - ScrollBar.SCROLL_BAR_W - 2*MyDraw.PANEL_INSET)/(120*scale);
            if (count > 1 && PAYLOAD != null && Boolean.getBoolean("airships.grid.labelsReady")) {
                Grid grid = new Grid(count, mode);
                List<List<Object>> rows = pack(items, count, Grid::module);
                bar.draw(d, x, y, w, h, rows, grid);
                return;
            }
        }
        bar.draw(d, x, y, w, h, items, mode);
    }

    public static String fit(MyDraw d, String name, int budget) {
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
        return module(row.get(0)) ? w/columns : w;
    }

    public int getHeight(List<Object> row, MyDraw d, int w) {
        int height = 0;
        int cell = width(row, w);
        for (Object item : row) height = Math.max(height, nativeRows.getHeight(item, d, cell));
        return height;
    }

    public void draw(List<Object> row, MyDraw d, int x, int y, int w) {
        int cell = width(row, w);
        for (Object item : row) {
            nativeRows.draw(item, d, x, y, cell);
            x += cell;
        }
    }
}
