import com.zarkonnen.airships.SteamBackend;
import com.codedisaster.steamworks.SteamAPI;

public class SteamCheck {
    public static void main(String[] args) throws Exception {
        SteamBackend.tick();
        if (SteamBackend.utils == null) throw new IllegalStateException("Steam initialization failed");
        try {
            SteamBackend.utils.isSteamRunningOnSteamDeck();
            Class.forName("com.zarkonnen.airships.EditPalettePanel", false,
                SteamCheck.class.getClassLoader()).getDeclaredMethods();
            System.out.println("Steam startup check passed");
        } finally {
            SteamAPI.shutdown();
        }
    }
}
