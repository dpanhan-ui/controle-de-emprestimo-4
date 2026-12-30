package dpanhan.proof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

class MdbProofTest {
    @Test
    @EnabledIfSystemProperty(named = "mdb.copy", matches = ".+")
    void ucanaccessReadsWritesReopensAndPreservesTheDisposableMdb() throws Exception {
        Path copy = Path.of(System.getProperty("mdb.copy"));

        MdbProof.Result result = MdbProof.verify(copy);

        assertEquals("Empresta", result.tableName());
        assertTrue(result.initialRowCount() >= 0);
        assertEquals(result.initialRowCount(), result.finalRowCount());
        assertTrue(result.columns().size() > 0);
        assertTrue(result.insertVerified());
        assertTrue(result.updateVerified());
        assertTrue(result.deleteVerified());
        assertTrue(result.reopenVerified());
        assertTrue(result.schemaUnchanged());
        assertTrue(result.integrityVerified());
        assertTrue(result.recordsUnchanged());
        assertTrue(result.dateRoundTripVerified());
        assertTrue(result.accentAndApostropheVerified());
    }
}
