package modulegrid;
import java.io.*;
import java.lang.instrument.*;
import java.security.*;
import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

public final class ModuleGridMod implements aml.api.AirshipsMod, ClassFileTransformer {
    static final String PKG = "com/zarkonnen/airships/";
    static final String TARGET = PKG + "EditPalettePanel";
    static final String MODE = PKG + "EditMode$1";
    static final String INFO = PKG + "EditInfoPanel";
    static final String INFO_HASH = "8783f1c1b8a1eea81def96bbb49aab57ea3e30ee61ebdf81b8dbb5968647bcb4";
    static final String MODE_HASH = "677dc88ac0fb25c453f4032559014a3f14b6f104d23837fca78036008c7e1efd";
    static final String HASH = "c75b2dc096b6b8db540fef9f8e4ce786f7b9ad789516b1072120005903efc988";
    private final Map<String,String> targets = new LinkedHashMap<>();
    private Logger log;

    public void initialize(aml.api.ModContext context) throws Exception {
        log = context.logger();
        targets.put(TARGET,HASH);
        targets.put(MODE,MODE_HASH);
        targets.put(INFO,INFO_HASH);
        for (String name : targets.keySet()) {
            try (InputStream in=ClassLoader.getSystemResourceAsStream(name+".class")) {
                if (in==null) throw new IOException("Missing "+name);
                String problem=mismatch(name,in);
                if (problem!=null) throw new IOException("Unsupported version of "+problem);
            }
        }
        System.setProperty("airships.grid.file", context.configDirectory().resolve("selector.properties").toString());
        for (String name : targets.keySet()) context.register(name,this);
    }

    private String mismatch(String name,InputStream in) throws IOException, NoSuchAlgorithmException {
        MessageDigest hash=MessageDigest.getInstance("SHA-256");
        byte[] buf=new byte[8192];
        for (int n;(n=in.read(buf))!=-1;) hash.update(buf,0,n);
        String actual=String.format("%064x",new BigInteger(1,hash.digest()));
        String expected=targets.get(name);
        return actual.equals(expected) ? null :
            name+" SHA-256 mismatch (expected "+expected+", received "+actual+")";
    }

    public byte[] transform(ClassLoader loader, String name, Class<?> type,
                            ProtectionDomain domain, byte[] input) {
        if (!targets.containsKey(name)) return null;
        boolean labels = MODE.equals(name);
        boolean info = INFO.equals(name);
        try {
            String problem=mismatch(name,new ByteArrayInputStream(input));
            if (problem!=null) {
                log.warning("Skipping patch for "+problem+
                    ". Input differs from startup resource. Check earlier transformers and class sources.");
                return null;
            }
            // Only valid for the exact class above. Preserve code lengths and
            // stack maps by making the old receiver the first static argument.
            byte[] b = input.clone();
            int base = info ? 378 : labels ? 1248 : 840;
            int ref = base + 5;
            if (info) {
                // Replace width * 0.30 only. Both native minimum checks remain.
                replace(b,6352,6358,184,ref>>8,ref);
                // EditInfoPanel.draw: use 5/4 line spacing for text, hover
                // rectangles and challenge highlights, and for myHeight.
                int draw=6352-497;
                replace(b,draw+204,draw+206,0,0);
                replace(b,draw+221,draw+225,8,104,7,108);
                for (int site : new int[]{669,742,767,804,900,984,1072,1156,
                                         1250,1321,1370,1415,1511,1619,1727,1835})
                    replace(b,draw+site+3,draw+site+7,8,104,7,108);
            } else if (labels) {
                // EditMode$1.draw. Keep instruction boundaries at all branch targets.
                int draw = 27265 - 1576;
                // Leave zero for the existing ifle to skip unsafe substring logic.
                byte[] code = {44,25,15,21,18,21,8,(byte)184,(byte)(ref>>8),(byte)ref,
                               58,15,0,0,0,3};
                System.arraycopy(code,0,b,draw+1576,code.length);
                // Pass the native price to the caption renderer before text measurement.
                replace(b, draw+1542, draw+1556, 25,17,184,4,233,58,17,21,5,16,64,100);
                // Fit artwork before the native renderer draws external parts.
                replace(b,draw+267,draw+275,44,24,10,184,4,245);
                // Selected-item controls are drawn in the toolbar. Preserve the
                // native predicates outside the grid and the tile's Replace action.
                for (int site : new int[]{2079,2152,2225}) {
                    int target=site==2079 ? 1261 : site==2152 ? 1273 : 1277;
                    replace(b,draw+site,draw+site+3,184,target>>8,target);
                }
                replace(b,draw+2060,draw+2074,21,4,184,5,1,54,4);
                // Extend the native click rectangle and both tooltip branches.
                replace(b,draw+1239,draw+1247,184,4,241,96);
                replace(b,draw+1886,draw+1892,184,4,241);
                replace(b,draw+1981,draw+1987,184,4,241);
            } else {
                // Preserve SPACE handling and read resize events once per editor tick.
                replace(b,17468,17475,184,3,81);
                // Share Search and Remove, then use the old Remove row for selection.
                replace(b,15379,15382,184,3,85);
                replace(b,15607,15610,184,3,89);
                for (int site : new int[]{15850, 15898}) {
                b[site] = (byte)184; // invokestatic
                b[site+1] = (byte)(ref>>8);
                b[site+2] = (byte)ref;
                }
            }
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buf);
            out.write(b, 0, 8);
            out.writeShort(base+(labels ? 34 : info ? 6 : 18));
            int end = info ? 5720 : labels ? 18811 : 13111;
            out.write(b, 10, end-10);
            out.writeByte(1); out.writeUTF(PKG + "Grid");
            out.writeByte(7); out.writeShort(base);
            out.writeByte(1); out.writeUTF(info ? "panelWidth" : labels ? "fit" : "render");
            out.writeByte(1); out.writeUTF(info ? "(I)I" : labels ?
                "(L"+PKG+"MyDraw;Ljava/lang/String;IZ)Ljava/lang/String;" :
                "(L"+PKG+"ScrollBar;L"+PKG+
                "MyDraw;IIIILjava/util/List;L"+PKG+"ScrollBar$ScrollElementAdapter;)V");
            out.writeByte(12); out.writeShort(base+2); out.writeShort(base+3);
            out.writeByte(10); out.writeShort(base+1); out.writeShort(base+4);
            if (!info && !labels) {
                method(out,846,"editorKeys","(Lcom/zarkonnen/catengine/Input;)Z");
                method(out,850,"search","(L"+PKG+"MyDraw;IIILjava/lang/String;Ljava/lang/String;L"+PKG+"InputRunnable;ZZ)V");
                method(out,854,"removeRow","(L"+PKG+"EditMode;L"+PKG+"MyDraw;IIIL"+PKG+"UniScreen;L"+PKG+"EditPalettePanel;)V");
            } else if (labels) {
                method(out,1254,"price","(Ljava/lang/String;)Ljava/lang/String;");
                String predicate="(Ljava/lang/Object;Ljava/lang/Object;)Z";
                method(out,1258,"inlineFlip",predicate);
                method(out,1262,"extent","(I)I");
                method(out,1266,"scaleArt","(L"+PKG+"MyDraw;D)V");
                method(out,1270,"inlineVertical",predicate);
                method(out,1274,"inlineVariant",predicate);
                method(out,1278,"buttonTop","(I)I");
            }
            out.write(b, end, b.length-end);
            if (labels) System.setProperty("airships.grid.labelsReady","true");
            return buf.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
    private static void replace(byte[] b, int start, int end, int... code) {
        if (code.length > end-start) throw new IllegalArgumentException();
        java.util.Arrays.fill(b,start,end,(byte)0);
        for (int v : code) b[start++] = (byte)v;
    }

    private static void method(DataOutputStream out, int index, String name, String desc) throws IOException {
        out.writeByte(1); out.writeUTF(name);
        out.writeByte(1); out.writeUTF(desc);
        out.writeByte(12); out.writeShort(index); out.writeShort(index+1);
        out.writeByte(10); out.writeShort(index<1248 ? 841 : 1249); out.writeShort(index+2);
    }
}
