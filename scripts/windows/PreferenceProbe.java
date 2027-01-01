import java.nio.file.Path;
import java.util.prefs.Preferences;

public final class PreferenceProbe {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("Expected write|check and a database path.");
        }

        Preferences preferences = Preferences.userRoot().node("dpanhan/desktop/config");
        String path = Path.of(args[1]).toAbsolutePath().normalize().toString();
        if ("write".equals(args[0])) {
            preferences.put("database.path", path);
            preferences.flush();
            return;
        }
        if ("check".equals(args[0])) {
            String savedPath = preferences.get("database.path", null);
            if (!path.equals(savedPath)) {
                throw new IllegalStateException("The selected MDB preference was not preserved.");
            }
            return;
        }
        throw new IllegalArgumentException("Expected write|check and a database path.");
    }
}
