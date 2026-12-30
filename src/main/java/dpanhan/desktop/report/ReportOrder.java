package dpanhan.desktop.report;

public enum ReportOrder {
    NAME("Nome"),
    DEVICE("Aparelho"),
    OLDEST_DATE("Data a partir do mais antigo"),
    NEWEST_DATE("Data a partir do mais recente");

    private final String label;

    ReportOrder(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
