package dpanhan.desktop.report;

import java.util.Objects;
import java.util.Set;

public record ReportCriteria(Set<Long> selectedLoanIds, ReportOrder order, String locationDate) {
    public ReportCriteria {
        selectedLoanIds = Set.copyOf(selectedLoanIds);
        Objects.requireNonNull(order, "order");
        locationDate = Objects.requireNonNullElse(locationDate, "");
    }
}
