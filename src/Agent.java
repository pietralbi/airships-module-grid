import java.io.*;
import java.lang.instrument.*;
import java.security.*;
import java.math.BigInteger;

public final class Agent implements ClassFileTransformer {
    static final String PKG = "com/zarkonnen/airships/";
    static final String TARGET = PKG + "EditPalettePanel";
    static final String HASH = "c75b2dc096b6b8db540fef9f8e4ce786f7b9ad789516b1072120005903efc988";
    public static void premain(String args, Instrumentation inst) {
        inst.addTransformer(new Agent());
    }

    public byte[] transform(ClassLoader loader, String name, Class<?> type,
                            ProtectionDomain domain, byte[] input) {
        if (!TARGET.equals(name)) return null;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(input);
            if (!new BigInteger(1, digest).equals(new BigInteger(HASH, 16))) {
                System.err.println("Grid disabled for unknown palette build");
                return null;
            }
            // Only valid for the exact class above. Preserve code lengths and
            // stack maps by making the old receiver the first static argument.
            byte[] b = input.clone();
            for (int site : new int[]{15850, 15898}) {
                b[site] = (byte)184; // invokestatic
                b[site+1] = 3;
                b[site+2] = 77; // Methodref #845
            }
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buf);
            out.write(b, 0, 8);
            out.writeShort(846);
            int end = 13111;
            out.write(b, 10, end-10);
            out.writeByte(1); out.writeUTF(PKG + "Grid");
            out.writeByte(7); out.writeShort(840);
            out.writeByte(1); out.writeUTF("render");
            out.writeByte(1); out.writeUTF("(L"+PKG+"ScrollBar;L"+PKG+
                "MyDraw;IIIILjava/util/List;L"+PKG+"ScrollBar$ScrollElementAdapter;)V");
            out.writeByte(12); out.writeShort(842); out.writeShort(843);
            out.writeByte(10); out.writeShort(841); out.writeShort(844);
            out.write(b, end, b.length-end);
            System.err.println("Grid palette transformed");
            return buf.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
