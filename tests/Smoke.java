package com.zarkonnen.airships;
import java.util.*;
public class Smoke {
    public static void main(String[] args) throws Exception {
        ClassLoader loader = Smoke.class.getClassLoader();
        Class<?> panel = Class.forName("com.zarkonnen.airships.EditPalettePanel", false, loader);
        panel.getDeclaredMethods();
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
