package org.archfinance.advisor.domain;

import java.util.List;
import org.archfinance.shared.InvestmentSnapshot;

public record AdvisorAnswer(String answer, List<Source> sources, InvestmentSnapshot operationData,
                            boolean reprompted) {
    public record Source(String regulation, String version, String category, String effectiveDate, String url) {}
}
