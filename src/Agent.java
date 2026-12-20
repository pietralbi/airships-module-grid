import java.io.*;
import java.lang.instrument.*;
import java.security.*;
import java.math.BigInteger;

public final class Agent implements ClassFileTransformer {
    static final String PKG = "com/zarkonnen/airships/";
    static final String TARGET = PKG + "EditPalettePanel";
    static final String MODE = PKG + "EditMode$1";
    static final String MODE_HASH = "677dc88ac0fb25c453f4032559014a3f14b6f104d23837fca78036008c7e1efd";
    static final String HASH = "c75b2dc096b6b8db540fef9f8e4ce786f7b9ad789516b1072120005903efc988";
    public static void premain(String args, Instrumentation inst) {
        inst.addTransformer(new Agent());
    }

    public byte[] transform(ClassLoader loader, String name, Class<?> type,
                            ProtectionDomain domain, byte[] input) {
        boolean labels = MODE.equals(name);
        if (!labels && !TARGET.equals(name)) return null;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(input);
            if (!new BigInteger(1, digest).equals(new BigInteger(labels ? MODE_HASH : HASH, 16))) {
                System.err.println("Grid disabled for unknown palette build");
                return null;
            }
            // Only valid for the exact class above. Preserve code lengths and
            // stack maps by making the old receiver the first static argument.
            byte[] b = input.clone();
            int base = labels ? 1248 : 840;
            int ref = base + 5;
            if (labels) {
                // draw offsets 1576..1591: fit(d, name, budget) -> local 15.
                // Leave zero for the existing ifle to skip unsafe substring logic.
                byte[] code = {44,25,15,21,18,(byte)184,(byte)(ref>>8),(byte)ref,
                               58,15,0,0,0,0,0,3};
                System.arraycopy(code,0,b,27265,code.length);
            } else for (int site : new int[]{15850, 15898}) {
                b[site] = (byte)184; // invokestatic
                b[site+1] = (byte)(ref>>8);
                b[site+2] = (byte)ref;
            }
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buf);
            out.write(b, 0, 8);
            out.writeShort(base+6);
            int end = labels ? 18811 : 13111;
            out.write(b, 10, end-10);
            out.writeByte(1); out.writeUTF(PKG + "Grid");
            out.writeByte(7); out.writeShort(base);
            out.writeByte(1); out.writeUTF(labels ? "fit" : "render");
            out.writeByte(1); out.writeUTF(labels ?
                "(L"+PKG+"MyDraw;Ljava/lang/String;I)Ljava/lang/String;" :
                "(L"+PKG+"ScrollBar;L"+PKG+
                "MyDraw;IIIILjava/util/List;L"+PKG+"ScrollBar$ScrollElementAdapter;)V");
            out.writeByte(12); out.writeShort(base+2); out.writeShort(base+3);
            out.writeByte(10); out.writeShort(base+1); out.writeShort(base+4);
            out.write(b, end, b.length-end);
            if (labels) System.setProperty("airships.grid.labelsReady","true");
            System.err.println(labels ? "Grid label guard installed" : "Grid palette transformed");
            return buf.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
