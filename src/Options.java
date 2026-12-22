package com.zarkonnen.airships;

import com.zarkonnen.catengine.Input;
import com.zarkonnen.catengine.Img;
import java.io.*;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.Properties;
import java.util.logging.Logger;

final class Options {
    private static final Logger LOG=Logger.getLogger("aml.modulegrid");
    static int columns=4;
    private static final String file=System.getProperty("airships.grid.file");
    static int width() {
        Properties p=new Properties();
        if (file!=null && Files.exists(Paths.get(file))) {
            try (InputStream in=Files.newInputStream(Paths.get(file))) {
                p.load(in);
            } catch (IOException | IllegalArgumentException e) { LOG.warning("Unable to read selector options: "+e); }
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
        } catch (IOException e) { LOG.warning("Unable to save selector options: "+e); }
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

    // Use the game's own toolbar layout, input handlers and UI atlas.
    private static final class LayoutButton extends UniScreen.Button {
        private final Img glyph;
        private final boolean width;
        private final int step;

        LayoutButton(Img glyph,boolean width,int step) {
            this.glyph=glyph;
            this.width=width;
            this.step=step;
        }
        public boolean visible(UniScreen screen) { return screen.intent instanceof EditShipIntent; }
        public Img icon(UniScreen screen) { return glyph; }
        public String text(UniScreen screen) { return tooltip(screen); }
        public String tooltip(UniScreen screen) {
            if (width) return (step<0?"Narrow sidebar (Page Down)":"Widen sidebar (Page Up)")+"  "+Grid.percent+"%";
            String count=actual==columns ? ""+columns : actual+" of "+columns+" fit";
            return (step<0?"Fewer columns":"More columns")+"  ("+count+")";
        }
        public boolean enabled(UniScreen screen) {
            if (width) return step<0 ? Grid.percent>25 : Grid.percent<50;
            return step<0 ? columns>1 : columns<8;
        }
        public void click(Input input,UniScreen screen) {
            if (!enabled(screen)) return;
            if (width) Grid.changeWidth(step);
            else { columns+=step; save(); }
        }
    }

    private static int actual;
    private static void install(UniScreen screen) {
        for (UniScreen.Button b:screen.buttons) if (b instanceof LayoutButton) return;
        // The toolbar packs from right to left. Use the fleet editor's + and -.
        screen.buttons.add(new LayoutButton(new Img("ui",272,512,16,16,false),false,1));
        screen.buttons.add(new LayoutButton(new Img("ui",256,512,16,16,false),false,-1));
        screen.buttons.add(new LayoutButton(UniScreen.RIGHT_ARROW,true,1));
        screen.buttons.add(new LayoutButton(UniScreen.LEFT_ARROW,true,-1));
    }

    static boolean search(MyDraw d,int x,int y,int w,String label,String key,
                          InputRunnable click,boolean on,boolean enabled) {
        int scale=AirshipGame.instance.currentGUIScale==GUIScale.LARGE ? 2 : 1;
        int available=w-ScrollBar.SCROLL_BAR_W-2*MyDraw.PANEL_INSET;
        actual=Grid.columns(available,6*scale,scale,(int)Math.ceil(d.textSize("$9999",AGame.FOUNT).x));
        int buttonWidth=(w-MyDraw.BUTTON_SPACING)/2;
        try {
            UniScreen screen=(UniScreen)us.get(click);
            install(screen);
            if (((EditShipIntent)intent.get(click)).mode!=EditMode.MODULES || buttonWidth<150*scale) {
                d.toggle(x,y,w,label,key,click,on,enabled);
                return false;
            }
            d.toggle(x,y,buttonWidth,label,key,click,on,enabled);
            EditMode.MODULES.drawRemove(d,x+w-buttonWidth,y,buttonWidth,screen,(EditPalettePanel)panel.get(click));
            return true;
        } catch (IllegalAccessException ex) { throw new IllegalStateException(ex); }
    }

    static void draw(MyDraw d,int x,int y,int w,int h,Object sample) {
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
