package com.zarkonnen.airships;

import java.util.*;
import com.zarkonnen.catengine.Img;
import com.zarkonnen.catengine.util.Pt;
import com.zarkonnen.catengine.util.Clr;
import com.zarkonnen.catengine.Input;

public final class Grid implements ScrollBar.ScrollElementAdapter<List<Object>> {
    private final int columns;
    private final ScrollBar.ScrollElementAdapter<Object> nativeRows;
    private static final ThreadLocal<Grid> ACTIVE = new ThreadLocal<>();
    private int tileHeight, line, gap;
    private int artWidth, artHeight;
    private Object entry;
    private String cost;
    private static final Clr TILE = new Clr(255,230,174,21);
    private static final Clr GOLD = new Clr(246,215,112);
    private boolean selected;
    private int lowerWidth;
    static int percent = Options.width();
    private static boolean resizing;

    public static boolean editorKeys(Input input) {
        resize(100,input.keyPressed("PRIOR") ? 1 : input.keyPressed("NEXT") ? -1 : 0);
        return input.keyDown("SPACE");
    }

    public static int panelWidth(int screenWidth) {
        int scale=AirshipGame.instance.currentGUIScale==GUIScale.LARGE ? 2 : 1;
        int controls=2*MyDraw.ICON_BUTTON_SZ+MyDraw.BUTTON_SPACING;
        return Math.max(screenWidth*percent/100,minimumPanel(scale,controls));
    }

    static int minimumPanel(int scale,int controls) {
        // Keep space for at least one sprite, two controls, scroll bar and insets.
        return Math.max(320,128*scale+controls);
    }

    static void changeWidth(int step) {
        percent=Math.max(25,Math.min(50,percent+step));
        Options.save();
    }

    static int resize(int screenWidth,int step) {
        if (!resizing && step!=0) changeWidth(step);
        resizing=step!=0;
        return screenWidth*percent/100;
    }

    Grid(int columns, ScrollBar.ScrollElementAdapter<Object> nativeRows) {
        this.columns = columns;
        this.nativeRows = nativeRows;
    }

    private static boolean sharedRow;

    public static void modeTab(MyDraw d,int x,int y,int w,String label,String key,
                               InputRunnable click,boolean on,boolean enabled) {
        int h=MyDraw.ICON_BUTTON_SZ;
        int inset=h+MyDraw.BUTTON_SPACING;
        int top=y+(MyDraw.BUTTON_H-h)/2;
        if (EditMode.MODULES.getName().equals(label)) {
            Options.button(d,x+w-h,top,h,h,"<","Narrow sidebar (Page Down)",()->changeWidth(-1));
            w-=inset;
        } else if (EditMode.ARMOUR.getName().equals(label)) {
            Options.button(d,x,top,h,h,">","Widen sidebar (Page Up)",()->changeWidth(1));
            x+=inset;
            w-=inset;
        }
        d.toggle(x,y,w,label,key,click,on,enabled);
    }

    public static void search(MyDraw d,int x,int y,int w,String label,String key,
                              InputRunnable click,boolean on,boolean enabled) {
        sharedRow=Options.search(d,x,y,w,label,key,click,on,enabled);
    }

    public static void render(ScrollBar bar, MyDraw d, int x, int y, int w, int h,
                              List<Object> items, ScrollBar.ScrollElementAdapter<Object> mode) {
        boolean hasToolbar=sharedRow;
        sharedRow=false;
        if (hasToolbar && mode == EditMode.MODULES && items != null) {
            int scale = AirshipGame.instance.currentGUIScale == GUIScale.LARGE ? 2 : 1;
            int gap = 6*scale;
            int available = w - ScrollBar.SCROLL_BAR_W - 2*MyDraw.PANEL_INSET;
            int controls = (int)Math.ceil(d.textSize("$9999",AGame.FOUNT).x);
            int count = columns(available,gap,scale,controls);
            if (PAYLOAD != null && PANEL != null && SHIP != null && Boolean.getBoolean("airships.grid.labelsReady")) {
                Grid grid = new Grid(count, mode);
                grid.gap = gap;
                grid.line = (int)Math.ceil(d.textSize("Ag", AGame.FOUNT).y)+2;
                List<List<Object>> rows = pack(items, count, Grid::module);
                bar.draw(d,x,y,w,h,rows,grid);
                return;
            }
        }
        bar.draw(d, x, y, w, h, items, mode);
    }

    static int columns(int available,int gap,int scale,int controls) {
        return Math.max(1, Math.min(Options.columns,(available+gap)/(Math.max(58*scale,controls+8)+gap)));
    }

    static final class Fit {
        final double scale;
        final int x,y;
        Fit(int x0,int y0,int x1,int y1,int w,int h,int lowerWidth,int line) {
            double beside=Math.min((double)w/(x1-x0),(double)h/(y1-y0));
            double below=Math.min((double)lowerWidth/(x1-x0),(double)(h-line)/(y1-y0));
            int inset=0;
            if (below>beside) {
                w=lowerWidth;
                h-=line;
                inset=line;
            }
            scale=Math.max(beside,below);
            x=3+(int)Math.floor((w-(x1-x0)*scale)/2-x0*scale);
            y=3+inset+(int)Math.floor((h-(y1-y0)*scale)/2-y0*scale);
        }
    }

    public static int extent(int spriteHeight) {
        Grid g = ACTIVE.get();
        return g == null ? spriteHeight + MyDraw.SCROLL_EL_SPACING + 4 : g.tileHeight;
    }

    public static int buttonTop(int y) {
        return ACTIVE.get()==null ? y : y+ACTIVE.get().line+2;
    }

    public static boolean inlineFlip(Object mode,Object entry) {
        return ACTIVE.get()==null && Options.allowed(mode,entry,0);
    }
    public static boolean inlineVertical(Object mode,Object entry) {
        return ACTIVE.get()==null && Options.allowed(mode,entry,1);
    }
    public static boolean inlineVariant(Object mode,Object entry) {
        return ACTIVE.get()==null && Options.allowed(mode,entry,2);
    }

    public static void scaleArt(MyDraw d, double scale) {
        Grid g = ACTIVE.get();
        if (g != null) {
            try {
                ModuleType type=(ModuleType)PAYLOAD.get(g.entry);
                Airship ship=(Airship)SHIP.get(g.entry);
                int left=0, top=0, right=type.getW(), bottom=type.getH();
                for (ExternalApp a : type.getExternalApps(ship.currentBonuses,false,false)) {
                    int dx=ship.flipped ? type.getW()-a.dx-a.app.width() : a.dx;
                    left=Math.min(left,dx);
                    top=Math.min(top,a.dy);
                    right=Math.max(right,dx+a.app.width());
                    bottom=Math.max(bottom,a.dy+a.app.height());
                }
                int x0=16*left, y0=16*top, x1=16*right, y1=16*bottom;
                WeaponAppearance weapon=type.weaponAppearance(ship.currentBonuses);
                if (weapon!=null) {
                    Img img=ship.flipped ? weapon.flippedbarrel : weapon.barrel;
                    if (weapon.barrelAnimation!=null) {
                        WeaponAppearance.BarrelAnimation anim=ship.flipped ?
                            weapon.flippedBarrelAnimation : weapon.barrelAnimation;
                        if (anim!=null && !anim.frames.isEmpty()) img=anim.frames.get(0);
                    }
                    Pt offset=ship.flipped ? weapon.flippedBarrelOffset : weapon.barrelOffset;
                    if (img!=null && offset!=null && type.getFireArc(ship.currentBonuses)!=null) {
                        double angle=type.getFireArc(ship.currentBonuses).getMiddle().radians;
                        double c=Math.abs(Math.cos(angle)), s=Math.abs(Math.sin(angle));
                        double cx=(int)offset.x+img.srcWidth/2.0, cy=(int)offset.y+img.srcHeight/2.0;
                        double rx=(c*img.srcWidth+s*img.srcHeight)/2;
                        double ry=(c*img.srcHeight+s*img.srcWidth)/2;
                        x0=Math.min(x0,(int)Math.floor(cx-rx));
                        y0=Math.min(y0,(int)Math.floor(cy-ry));
                        x1=Math.max(x1,(int)Math.ceil(cx+rx));
                        y1=Math.max(y1,(int)Math.ceil(cy+ry));
                    }
                }
                // Wide sprites may fit better below the price than beside it.
                Fit fit=new Fit(x0,y0,x1,y1,g.artWidth,g.artHeight,g.lowerWidth,g.line);
                scale=fit.scale;
                d.shift(fit.x,fit.y);
            } catch (IllegalAccessException ignored) { }
        }
        d.scale(scale,scale);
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

    private static final java.lang.reflect.Field PAYLOAD = field("o"), SHIP = field("ship"), PANEL = field("p");
    private static java.lang.reflect.Field field(String name) {
        try {
            return Class.forName("com.zarkonnen.airships.EditMode$Entry").getField(name);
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
        if (!module(row.get(0))) return nativeRows.getHeight(row.get(0),d,w);
        return Math.max(3*line,line+MyDraw.ICON_BUTTON_SZ+8)+6;
    }

    private boolean replacing(Object item) {
        try {
            return ((EditPalettePanel)PANEL.get(item)).replaceModuleSrc!=null;
        } catch (IllegalAccessException e) { return true; }
    }

    public void draw(List<Object> row, MyDraw d, int x, int y, int w) {
        int cell = width(row, w);
        if (!module(row.get(0))) {
            nativeRows.draw(row.get(0),d,x,y,w);
            return;
        }
        tileHeight = getHeight(row,d,w)-6;
        int reserve=(int)Math.ceil(d.textSize("$9999",AGame.FOUNT).x);
        for (Object item : row) {
            cost = "";
            selected=false;
            entry=item;
            artHeight=tileHeight-6;
            int controlWidth=replacing(item) ? MyDraw.ICON_BUTTON_SZ : 0;
            artWidth=Math.max(1,cell-7-Math.max(reserve,controlWidth));
            lowerWidth=Math.max(1,cell-7-controlWidth);
            d.rect(TILE,x,y,cell,tileHeight);
            ACTIVE.set(this);
            try {
                nativeRows.draw(item, d, x, y, cell);
            } finally {
                ACTIVE.remove();
            }
            int priceWidth=(int)Math.ceil(d.textSize(cost,AGame.FOUNT).x);
            if (selected) d.rect(GOLD,x,y+tileHeight-2,cell,2);
            d.text((selected ? MyDraw.SELECTED_C : "")+cost,AGame.FOUNT,x+cell-priceWidth-3,y+1);
            x += cell+gap;
        }
    }
}
