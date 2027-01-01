package dpanhan.desktop.loan;

public record LoanSummary(long id, String beneficiaryName) {
    @Override
    public String toString() {
        return beneficiaryName + " (" + id + ")";
    }
}
