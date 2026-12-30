package dpanhan.desktop.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class MdbDatabaseValidatorTest {
    private final MdbDatabaseValidator validator = new MdbDatabaseValidator();

    @Test
    void missingDatabaseIsReportedWithoutCreatingAnMdb() {
        Path missingDatabase = Path.of("build", "not-configured-Empr.mdb").toAbsolutePath().normalize();
        assertFalse(Files.exists(missingDatabase));

        DatabaseValidationException error =
                assertThrows(DatabaseValidationException.class, () -> validator.validate(missingDatabase));

        assertEquals("O arquivo MDB selecionado não existe ou não pode ser lido.", error.getMessage());
        assertFalse(Files.exists(missingDatabase));
    }

    @Test
    void aDirectoryCannotBeUsedAsTheDatabase() {
        DatabaseValidationException error =
                assertThrows(DatabaseValidationException.class, () -> validator.validate(Path.of(".").toAbsolutePath()));

        assertEquals("O arquivo MDB selecionado não existe ou não pode ser lido.", error.getMessage());
    }
}
