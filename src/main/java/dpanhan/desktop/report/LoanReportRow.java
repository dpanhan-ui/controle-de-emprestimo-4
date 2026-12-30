package dpanhan.desktop.report;

import java.time.LocalDate;

public record LoanReportRow(
        long id,
        String device,
        String beneficiaryName,
        String address,
        String city,
        String responsibleDocument,
        String beneficiaryPhone,
        String responsibleName,
        String responsiblePhone,
        LocalDate loanDate) {}
