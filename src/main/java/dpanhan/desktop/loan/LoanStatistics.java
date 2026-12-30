package dpanhan.desktop.loan;

import java.util.List;

public record LoanStatistics(List<EquipmentStatistic> byEquipment, long totalLoans) {
    public LoanStatistics {
        byEquipment = List.copyOf(byEquipment);
    }
}
