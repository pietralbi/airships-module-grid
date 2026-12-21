public class NativeProbe {
    public static void main(String[] args) throws Exception {
        Class.forName("com.zarkonnen.airships.EditMode$1",false,Thread.currentThread().getContextClassLoader()).getDeclaredMethods();
        String active=Boolean.toString(Boolean.getBoolean("airships.grid.labelsReady"));
        java.nio.file.Files.write(java.nio.file.Paths.get("native-ok"),active.getBytes("UTF-8"));
    }
}
