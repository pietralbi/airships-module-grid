package com.zarkonnen.airships;
import java.util.*;
public class Smoke {
    public static void main(String[] args) throws Exception {
        if (args.length>0) {
            if (args[0].equals("save")) {
                Grid.percent=35;
                Options.screen=1920;
                Options.columns=6;
                for (String name : new String[]{"startWidth","startX","dragging"}) {
                    java.lang.reflect.Field field=Options.class.getDeclaredField(name);
                    field.setAccessible(true);
                    if (name.equals("dragging")) field.setBoolean(null,true);
                    else field.setInt(null,name.equals("startWidth")?35:500);
                }
                boolean[] down={true};
                Class<com.zarkonnen.catengine.Input> type=com.zarkonnen.catengine.Input.class;
                com.zarkonnen.catengine.Input input=type.cast(java.lang.reflect.Proxy.newProxyInstance(
                    type.getClassLoader(),new Class<?>[]{type},(proxy,method,parameters) -> {
                        if (method.getName().equals("cursor")) return new com.zarkonnen.catengine.util.Pt(692,400);
                        if (method.getName().equals("mouseDown"))
                            return down[0]?new com.zarkonnen.catengine.util.Pt(500,400):null;
                        throw new AssertionError(method);
                    }));
                Options.track(input);
                if (Grid.percent!=45) throw new AssertionError("Drag did not resize panel");
                down[0]=false;
                Options.track(input);
            } else {
                if (Grid.percent!=45 || Options.columns!=6) throw new AssertionError("Preferences lost");
                if (Grid.columns(600,6,1,55)!=6 || Grid.columns(700,6,1,55)!=6)
                    throw new AssertionError("Column count changed with width");
                System.out.println("Preferences restored in a fresh JVM");
            }
            return;
        }
        ClassLoader loader = Smoke.class.getClassLoader();
        Class<?> panel = Class.forName("com.zarkonnen.airships.EditPalettePanel", false, loader);
        panel.getDeclaredMethods();
        Class.forName("com.zarkonnen.airships.EditInfoPanel", false, loader).getDeclaredMethods();
        Class.forName("com.zarkonnen.airships.EditMode$1", false, loader).getDeclaredMethods();
        if (!Boolean.getBoolean("airships.grid.labelsReady")) throw new AssertionError("Missing label guard");
        Grid.class.getMethod("fit", MyDraw.class, String.class, int.class, boolean.class);
        if (Grid.resize(1920,0)!=672 || Grid.resize(1920,5)!=768 || Grid.resize(1920,5)!=768
                || Grid.resize(1920,0)!=768 || Grid.resize(1920,-5)!=672)
            throw new AssertionError("Panel resize or key repeat");
        int checks=0;
        for (int scale : new int[]{1,2}) for (int screen : new int[]{1280,1600,1920,2560,3840})
        for (int pct=25;pct<=50;pct+=5) for (int buttons=0;buttons<=4;buttons++) {
            int panelWidth=Math.max(Grid.minimumPanel(scale,77*scale),screen*pct/100);
            int available=panelWidth-86*scale, gap=6*scale;
            int count=Grid.columns(available,gap,scale,77*scale);
            if (screen==1920 && pct==35 && scale==1 && count!=4) throw new AssertionError();
            int cell=(available+gap)/count-gap;
            int controls=(buttons==0?0:buttons==1?36:77)*scale;
            int price=56*scale, line=24*scale, height=(buttons>2?109:72)*scale;
            for (int w : new int[]{16,32,48,96,186}) for (int h : new int[]{16,48,120}) {
                int upper=Math.max(1,cell-7-Math.max(price,controls));
                int lower=Math.max(1,cell-7-controls);
                Grid.Fit f=new Grid.Fit(-8,-4,w-8,h-4,upper,height-6,lower,line);
                double right=f.x+(w-8)*f.scale, top=f.y-4*f.scale;
                if (f.x-8*f.scale<1 || top<1 || f.y+(h-4)*f.scale>height-2 ||
                        right>cell-controls || (top<line+1 && right>cell-price-3))
                    throw new AssertionError("Collision at "+screen+"/"+scale+"/"+pct+"/"+buttons);
                checks++;
            }
        }
        System.out.println(checks+" sprite layout checks passed");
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
