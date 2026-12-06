package org.archfinance.shared;

import java.math.BigDecimal;
import java.util.List;

public sealed interface InvestmentSnapshot {
    record Position(String ticker, BigDecimal quantity, BigDecimal amountBrl, boolean transferable) {}

    record Portfolio(List<Position> positions) implements InvestmentSnapshot {}

    record Simulation(String destination, List<String> eligible, List<String> ineligible,
                      BigDecimal eligibleAmountBrl) implements InvestmentSnapshot {}
}
