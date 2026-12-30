package dpanhan.desktop.config;

import java.nio.file.Path;
import java.util.Optional;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

public final class MdbPathSettings {
    private static final String DATABASE_PATH_KEY = "database.path";

    private final Preferences preferences;

    public MdbPathSettings() {
        this(Preferences.userNodeForPackage(MdbPathSettings.class));
    }

    MdbPathSettings(Preferences preferences) {
        this.preferences = preferences;
    }

    public Optional<Path> load() {
        String path = preferences.get(DATABASE_PATH_KEY, null);
        if (path == null || path.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(Path.of(path).toAbsolutePath().normalize());
    }

    public void save(Path path) throws BackingStoreException {
        preferences.put(DATABASE_PATH_KEY, path.toAbsolutePath().normalize().toString());
        preferences.flush();
    }
}
