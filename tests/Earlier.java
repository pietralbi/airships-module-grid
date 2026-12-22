package fixture;

import aml.api.*;
import java.lang.instrument.ClassFileTransformer;
import java.nio.charset.StandardCharsets;
import java.security.ProtectionDomain;

// Change only the SourceFile constant, keeping the editor class verifiable.
public final class Earlier implements AirshipsMod, ClassFileTransformer {
    public void initialize(ModContext context) {
        context.register("com/zarkonnen/airships/EditMode$1",this);
    }

    public byte[] transform(ClassLoader loader,String name,Class<?> type,
                            ProtectionDomain domain,byte[] input) {
        int offset=new String(input,StandardCharsets.ISO_8859_1).indexOf("EditMode.java");
        if (offset<0) throw new AssertionError("Missing SourceFile constant");
        byte[] changed=input.clone();
        changed[offset]='X';
        return changed;
    }
}
