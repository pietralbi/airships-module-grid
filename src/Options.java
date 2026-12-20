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
    static int columns=4;
    private static final String file=System.getProperty("airships.grid.file");
    private static final Clr GOLD=new Clr(238,213,132), BACK=new Clr(103,80,54);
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

    private static final Method[] predicates=new Method[3];
    private static final Constructor<?>[] actions=new Constructor<?>[3];
    private static Constructor<?> entry;
    private static Field us,panel,ship,intent;
    static {
        try {
            String prefix="com.zarkonnen.airships.EditMode$";
            Class<?> e=Class.forName(prefix+"Entry"), mode=Class.forName(prefix+"1",false,Options.class.getClassLoader());
            entry=e.getConstructor(Object.class,UniScreen.class,EditPalettePanel.class,Airship.class);
            Class<?> search=Class.forName("com.zarkonnen.airships.EditPalettePanel$2");
            us=search.getDeclaredField("val$us");
            panel=search.getDeclaredField("val$epp");
            ship=search.getDeclaredField("val$ship");
            intent=search.getDeclaredField("val$esi");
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

    static void button(MyDraw d,int x,int y,int w,int h,String text,String tip,Runnable click) {
        d.rect(BACK,x,y,w,h);
        d.rect(GOLD,x,y+h-2,w,2);
        Pt size=d.textSize(text,AGame.FOUNT);
        d.text(text,AGame.FOUNT,x+(int)(w-size.x)/2,y+(int)(h-size.y)/2);
        d.tooltip(x,y,w,h,tip);
        if (click!=null) d.hook(x,y,w,h,new Hook(Hook.Type.MOUSE_1_CLICKED) {
            public void run(Input input,Pt pt,Type type) { click.run(); }
        });
    }

    // Reserve a single native toolbar slot so the group scrolls as a unit.
    private static final class LayoutButtons extends UniScreen.Button {
        String spacer="";
        int actual, measuredHeight;
        public boolean visible(UniScreen screen) { return screen.intent instanceof EditShipIntent; }
        public String text(UniScreen screen) { return spacer; }
        public boolean enabled(UniScreen screen) { return false; }
        public void click(Input input,UniScreen screen) {}
        public void renderExtra(UniScreen screen,MyDraw d,int x,int y,int w,int h) {
            int pad=MyDraw.BUTTON_SPACING/2;
            int key=h*3/4;
            int title=w-4*key-5*pad;
            d.rect(BACK,x,y,w,h);
            button(d,x,y,key,h,"<","Narrow sidebar (Page Down)",()->Grid.changeWidth(-1));
            button(d,x+key+pad,y,key,h,">","Widen sidebar (Page Up)",()->Grid.changeWidth(1));
            int minus=x+2*key+3*pad;
            button(d,minus,y,key,h,"-","Fewer columns",()->{ columns=Math.max(1,columns-1);save(); });
            button(d,minus+key+pad,y,title,h,"Cols "+columns,"Columns: "+columns+" requested, "+actual+" fit",null);
            button(d,x+w-key,y,key,h,"+","More columns",()->{ columns=Math.min(8,columns+1);save(); });
        }
    }

    private static void install(UniScreen screen,MyDraw d,int actual) {
        LayoutButtons group=null;
        for (UniScreen.Button b:screen.buttons) if (b instanceof LayoutButtons) { group=(LayoutButtons)b; break; }
        if (group==null) { group=new LayoutButtons(); screen.buttons.add(group); }
        group.actual=actual;
        if (group.measuredHeight==MyDraw.BUTTON_H) return;
        group.measuredHeight=MyDraw.BUTTON_H;
        int target=4*(MyDraw.BUTTON_H*3/4)+5*(MyDraw.BUTTON_SPACING/2)
            +(int)Math.ceil(d.textSize("Cols 8",AGame.FOUNT).x)+5;
        String spaces="";
        while (spaces.length()<64 && d.textSize(spaces,AGame.BIG_FOUNT).x+MyDraw.BUTTON_EXTRA_W<target)
            spaces+=" ";
        group.spacer=spaces;
    }

    static boolean search(MyDraw d,int x,int y,int w,String label,String key,
                          InputRunnable click,boolean on,boolean enabled) {
        int h=MyDraw.ICON_BUTTON_SZ;
        int scale=AirshipGame.instance.currentGUIScale==GUIScale.LARGE ? 2 : 1;
        int available=w-ScrollBar.SCROLL_BAR_W-2*MyDraw.PANEL_INSET;
        int actual=Grid.columns(available,6*scale,scale,(int)Math.ceil(d.textSize("$9999",AGame.FOUNT).x));
        int buttonWidth=Math.min(w-3*h-24,w/2);
        try {
            install((UniScreen)us.get(click),d,actual);
            if (((EditShipIntent)intent.get(click)).mode!=EditMode.MODULES || buttonWidth<112*scale) {
                d.toggle(x,y,w,label,key,click,on,enabled);
                return false;
            }
        } catch (IllegalAccessException ex) { throw new IllegalStateException(ex); }
        d.toggle(x,y,buttonWidth,label,key,click,on,enabled);
        draw(d,x+buttonWidth+5,y,w-buttonWidth-5,h,click);
        return true;
    }

    private static void draw(MyDraw d,int x,int y,int w,int h,Object sample) {
        int pad=4;

        int right=x+w;
        y+=(MyDraw.BUTTON_H-h)/2;
        int left=x;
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
