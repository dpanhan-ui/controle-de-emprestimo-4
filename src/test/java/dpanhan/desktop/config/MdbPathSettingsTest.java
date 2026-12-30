package dpanhan.desktop.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;
import java.util.prefs.Preferences;
import org.junit.jupiter.api.Test;

class MdbPathSettingsTest {
    @Test
    void selectedDatabasePathIsSavedForTheCurrentUser() throws Exception {
        Preferences preferences =
                Preferences.userRoot().node("dpanhan/desktop/tests/" + UUID.randomUUID());
        try {
            MdbPathSettings settings = new MdbPathSettings(preferences);
            Path selectedPath = Path.of("existing-data", "Empr.mdb").toAbsolutePath().normalize();

            settings.save(selectedPath);

            assertEquals(Optional.of(selectedPath), settings.load());
        } finally {
            preferences.removeNode();
            preferences.flush();
        }
    }

    @Test
    void noDatabaseIsConfiguredForANewUser() throws Exception {
        Preferences preferences =
                Preferences.userRoot().node("dpanhan/desktop/tests/" + UUID.randomUUID());
        try {
            assertTrue(new MdbPathSettings(preferences).load().isEmpty());
        } finally {
            preferences.removeNode();
            preferences.flush();
        }
    }
}
