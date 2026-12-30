package dpanhan.desktop.loan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

class LoanRepositoryTest {
    @Test
    @EnabledIfSystemProperty(named = "mdb.copy", matches = ".+")
    void persistedLoansCanBeListedSelectedUpdatedDeletedAndCountedByEquipment() {
        LoanRepository repository = new LoanRepository(Path.of(System.getProperty("mdb.copy")));
        String equipment = "TEST-" + UUID.randomUUID().toString().substring(0, 12);
        List<Long> insertedIds = new ArrayList<>();

        try {
            long originalTotal = repository.statistics().totalLoans();
            long firstId = repository.create(loan(equipment, "Beneficiário Teste Z"));
            insertedIds.add(firstId);
            long secondId = repository.create(loan(equipment, "Beneficiário Teste A"));
            insertedIds.add(secondId);
            long thirdId = repository.create(loan(equipment, "Beneficiário Teste A"));
            insertedIds.add(thirdId);

            List<LoanSummary> insertedLoans = repository.list().stream()
                    .filter(item -> insertedIds.contains(item.id()))
                    .toList();
            assertEquals(List.of(secondId, thirdId, firstId),
                    insertedLoans.stream().map(LoanSummary::id).toList());
            assertEquals(loan(equipment, "Beneficiário Teste Z").withId(firstId),
                    repository.findById(firstId).orElseThrow());
            assertEquals(originalTotal + 3, repository.statistics().totalLoans());
            assertEquals(3, repository.statistics().byEquipment().stream()
                    .filter(item -> item.equipment().equals(equipment))
                    .findFirst().orElseThrow().count());

            for (int field = 0; field < 9; field++) {
                Loan current = repository.findById(firstId).orElseThrow();
                Loan revised = changeOneField(current, field);
                repository.update(revised);
                assertEquals(revised, repository.findById(firstId).orElseThrow());
            }

            repository.delete(firstId);
            insertedIds.remove(firstId);
            assertFalse(repository.findById(firstId).isPresent());
            assertTrue(repository.list().stream().noneMatch(item -> item.id() == firstId));
        } finally {
            insertedIds.forEach(repository::delete);
        }
    }

    private static Loan loan(String equipment, String beneficiaryName) {
        return new Loan(0, equipment, "Cidade Teste", LocalDate.of(2026, 3, 15),
                "Endereço Teste", beneficiaryName, "RG Teste", "Telefone Teste",
                "Responsável Teste", "Telefone Resp. Teste");
    }

    private static Loan changeOneField(Loan loan, int field) {
        return switch (field) {
            case 0 -> new Loan(loan.id(), "TESTE aparelho", loan.city(), loan.loanDate(), loan.address(),
                    loan.beneficiaryName(), loan.responsibleDocument(), loan.beneficiaryPhone(),
                    loan.responsibleName(), loan.responsiblePhone());
            case 1 -> new Loan(loan.id(), loan.equipment(), "Cidade nova", loan.loanDate(), loan.address(),
                    loan.beneficiaryName(), loan.responsibleDocument(), loan.beneficiaryPhone(),
                    loan.responsibleName(), loan.responsiblePhone());
            case 2 -> new Loan(loan.id(), loan.equipment(), loan.city(), LocalDate.of(2026, 3, 18),
                    loan.address(), loan.beneficiaryName(), loan.responsibleDocument(), loan.beneficiaryPhone(),
                    loan.responsibleName(), loan.responsiblePhone());
            case 3 -> new Loan(loan.id(), loan.equipment(), loan.city(), loan.loanDate(), "Endereço alterado",
                    loan.beneficiaryName(), loan.responsibleDocument(), loan.beneficiaryPhone(),
                    loan.responsibleName(), loan.responsiblePhone());
            case 4 -> new Loan(loan.id(), loan.equipment(), loan.city(), loan.loanDate(), loan.address(),
                    "Beneficiário alterado", loan.responsibleDocument(), loan.beneficiaryPhone(),
                    loan.responsibleName(), loan.responsiblePhone());
            case 5 -> new Loan(loan.id(), loan.equipment(), loan.city(), loan.loanDate(), loan.address(),
                    loan.beneficiaryName(), "RG alterado", loan.beneficiaryPhone(),
                    loan.responsibleName(), loan.responsiblePhone());
            case 6 -> new Loan(loan.id(), loan.equipment(), loan.city(), loan.loanDate(), loan.address(),
                    loan.beneficiaryName(), loan.responsibleDocument(), "Fone alterado",
                    loan.responsibleName(), loan.responsiblePhone());
            case 7 -> new Loan(loan.id(), loan.equipment(), loan.city(), loan.loanDate(), loan.address(),
                    loan.beneficiaryName(), loan.responsibleDocument(), loan.beneficiaryPhone(),
                    "Responsável alterado", loan.responsiblePhone());
            case 8 -> new Loan(loan.id(), loan.equipment(), loan.city(), loan.loanDate(), loan.address(),
                    loan.beneficiaryName(), loan.responsibleDocument(), loan.beneficiaryPhone(),
                    loan.responsibleName(), "Fone resp alterado");
            default -> throw new IllegalArgumentException("Invalid field index");
        };
    }
}
