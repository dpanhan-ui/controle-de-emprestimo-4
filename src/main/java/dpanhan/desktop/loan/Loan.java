package dpanhan.desktop.loan;

import java.time.LocalDate;

public record Loan(
        long id,
        String equipment,
        String city,
        LocalDate loanDate,
        String address,
        String beneficiaryName,
        String responsibleDocument,
        String beneficiaryPhone,
        String responsibleName,
        String responsiblePhone) {

    public Loan withId(long newId) {
        return new Loan(newId, equipment, city, loanDate, address, beneficiaryName, responsibleDocument,
                beneficiaryPhone, responsibleName, responsiblePhone);
    }

    @Override
    public String toString() {
        return "Loan[id=" + id + "]";
    }
}
