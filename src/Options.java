package com.zarkonnen.airships;

import com.zarkonnen.catengine.Hook;
import com.zarkonnen.catengine.Input;
import com.zarkonnen.catengine.Img;
import com.zarkonnen.catengine.util.Pt;
import com.zarkonnen.catengine.util.Clr;
import java.io.*;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.Properties;

final class Options {
    static int columns=4, screen;
    private static final String file=System.getProperty("airships.grid.file");
    private static final Clr GOLD=new Clr(238,213,132), BACK=new Clr(103,80,54);
    private static boolean dragging;
    private static int startX,startWidth;

    static int width() {
        Properties p=new Properties();
        if (file!=null && Files.exists(Paths.get(file))) {
            try (InputStream in=Files.newInputStream(Paths.get(file))) {
                p.load(in);
            } catch (IOException | IllegalArgumentException e) { System.err.println(e); }
        }
        columns=value(p.getProperty("columns"),1,8,4);
        return value(System.getProperty("airships.grid.percent",p.getProperty("width")),25,50,35);
    }

    private static int value(String s,int min,int max,int fallback) {
        try { return Math.min(max,Math.max(min,Integer.parseInt(s))); }
        catch (NumberFormatException e) { return fallback; }
    }

    static void save() {
        if (file==null) return;
        Properties p=new Properties();
        p.setProperty("width",Integer.toString(Grid.percent));
        p.setProperty("columns",Integer.toString(columns));
        Path dest=Paths.get(file), tmp=Paths.get(file+".tmp");
        try {
            try(OutputStream out=Files.newOutputStream(tmp)) { p.store(out,"Airships selector"); }
            Files.move(tmp,dest,StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) { System.err.println("Unable to save selector options: "+e); }
    }

    static int dragWidth(int original,int delta,int width) {
        return Math.max(25,Math.min(50,original+5*Math.round(20f*delta/Math.max(1,width))));
    }

    static void track(Input input) {
        if (!dragging) return;
        if (input.mouseDown()==null) {
            dragging=false;
            save();
        } else {
            Grid.percent=dragWidth(startWidth,(int)input.cursor().x-startX,screen);
        }
    }

    private static final Method[] predicates=new Method[3];
    private static final Constructor<?>[] actions=new Constructor<?>[3];
    private static Constructor<?> entry;
    private static Field us,panel,ship;
    static {
        try {
            String prefix="com.zarkonnen.airships.EditMode$";
            Class<?> e=Class.forName(prefix+"Entry"), mode=Class.forName(prefix+"1",false,Options.class.getClassLoader());
            entry=e.getConstructor(Object.class,UniScreen.class,EditPalettePanel.class,Airship.class);
            us=e.getField("us"); panel=e.getField("p"); ship=e.getField("ship");
            String[] names={"canFlip","canFlipVertically","canVary"};
            for (int i=0;i<3;i++) {
                predicates[i]=mode.getDeclaredMethod(names[i],e);
                predicates[i].setAccessible(true);
                actions[i]=Class.forName(prefix+"1$"+(3+i)).getDeclaredConstructor(mode,e,e);
                actions[i].setAccessible(true);
            }
        } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); }
    }

    static boolean allowed(Object mode,Object item,int i) {
        try { return (Boolean)predicates[i].invoke(mode,item); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static void button(MyDraw d,int x,int y,int w,int h,String text,String tip,Runnable click) {
        d.rect(BACK,x,y,w,h);
        d.rect(GOLD,x,y+h-2,w,2);
        Pt size=d.textSize(text,AGame.FOUNT);
        d.text(text,AGame.FOUNT,x+(int)(w-size.x)/2,y+(int)(h-size.y)/2);
        d.tooltip(x,y,w,h,tip);
        if (click!=null) d.hook(x,y,w,h,new Hook(Hook.Type.MOUSE_1_CLICKED) {
            public void run(Input input,Pt pt,Type type) { click.run(); }
        });
    }

    static void draw(MyDraw d,int x,int y,int w,int strip,int actual,Object sample) {
        int h=strip-8;
        int pad=4;
        int grip=Math.min(w/4, (int)d.textSize("< 50% >",AGame.FOUNT).x+18);
        int right=x+w-grip;
        y+=2;
        String title="Columns "+columns;
        int titleW=(int)Math.ceil(d.textSize(title,AGame.FOUNT).x)+10;
        if (titleW+5*h+grip+32>w) {
            title=""+columns;
            titleW=h;
        }
        button(d,x,y,h,h,"-","Fewer columns",()->{ columns=Math.max(1,columns-1);save(); });
        int mid=x+h+pad;
        d.text(title,AGame.FOUNT,mid+4,y+(int)(h-d.textSize(title,AGame.FOUNT).y)/2);
        d.tooltip(mid,y,titleW,h,"Columns: "+columns+" requested, "+actual+" fit");
        button(d,mid+titleW,y,h,h,"+","More columns",()->{ columns=Math.min(8,columns+1);save(); });
        int left=mid+titleW+h+pad;
        button(d,right,y,grip,h,"< "+Grid.percent+"% >","Drag to resize. Page Up widens, Page Down narrows.",null);
        d.hook(right,y,grip,h,new Hook(Hook.Type.MOUSE_1_DOWN,Hook.Type.MOUSE_1_CLICKED) {
            public void run(Input input,Pt pt,Type type) {
                if (!dragging && type==Type.MOUSE_1_DOWN) {
                    dragging=true; startX=(int)input.cursor().x; startWidth=Grid.percent;
                }
            }
        });
        if (sample==null) return;
        try {
            EditPalettePanel p=(EditPalettePanel)panel.get(sample);
            UniScreen screen=(UniScreen)us.get(sample);
            ModuleType selected=p.modSel(screen);
            if (selected==null) {
                String hint="Select a module";
                if (d.textSize(hint,AGame.FOUNT).x+12<right-left)
                    d.text(hint,AGame.FOUNT,left+8,y+(int)(h-d.textSize(hint,AGame.FOUNT).y)/2);
                return;
            }
            Object item=entry.newInstance(selected,screen,p,ship.get(sample));
            EditMode mode=EditMode.MODULES;
            int pos=right;
            for (int i=2;i>=0;i--) {
                if (!allowed(mode,item,i)) continue;
                pos-=h+pad;
                Img icon=i==2 ? selected.getVariantGroupHeadOrThis().variantType().icon :
                    (Img)mode.getClass().getField(i==0?"FLIP":"FLIP_V").get(mode);
                Runnable action=(Runnable)actions[i].newInstance(mode,item,item);
                d.iconButton(pos,y,icon,action,true);
                d.tooltip(pos,y,h,h,i==2?"Change variant":i==1?"Flip vertically":"Flip horizontally");
            }
            int budget=pos-left-12;
            String name=Grid.fitLabel(selected.getName(),budget,t->d.textSize(t,AGame.FOUNT).x);
            d.text(MyDraw.SELECTED_C+name,AGame.FOUNT,left+6,y+(int)(h-d.textSize("Ag",AGame.FOUNT).y)/2);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
}
