package com.zarkonnen.airships;
import java.util.*;
public class Smoke {
    public static void main(String[] args) throws Exception {
        ClassLoader loader = Smoke.class.getClassLoader();
        Class<?> panel = Class.forName("com.zarkonnen.airships.EditPalettePanel", false, loader);
        panel.getDeclaredMethods();
        Class.forName("com.zarkonnen.airships.EditMode$1", false, loader).getDeclaredMethods();
        if (!Boolean.getBoolean("airships.grid.labelsReady")) throw new AssertionError("Missing label guard");
        Grid.class.getMethod("fit", MyDraw.class, String.class, int.class, boolean.class);
        for (String name : new String[]{"", "A", "ABC", "Long module name", "\ud83d\ude80abcde"}) {
            for (int budget=-10; budget<=30; budget++) {
                String label = Grid.fitLabel(name, budget, String::length);
                if (label.length() > Math.max(0,budget) || (budget>=name.length() && !label.equals(name)))
                    throw new AssertionError(label);
            }
        }
        if (!Grid.fitLabel("Ammo store", 6, String::length).equals("Amm...")) throw new AssertionError();
        Grid.class.getMethod("render", ScrollBar.class, MyDraw.class, int.class, int.class,
            int.class, int.class, List.class, ScrollBar.ScrollElementAdapter.class);
        List<Object> items = Arrays.asList("A",1,2,3,"B",4,"C","D");
        List<List<Object>> rows = Grid.pack(items, 2, i -> i instanceof Integer);
        if (!rows.toString().equals("[[A], [1, 2], [3], [B], [4], [C], [D]]"))
            throw new AssertionError(rows);
        for (int c=1; c<=8; c++) for (int n : new int[]{0,1,7,5000}) {
            List<Object> data = Collections.nCopies(n, 1);
            if (Grid.pack(data,c,i -> true).size() != (n+c-1)/c) throw new AssertionError();
        }
        System.out.println("Class verification and row packing passed");
    }
}
