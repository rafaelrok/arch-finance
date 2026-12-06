package org.archfinance.investments.domain;

import java.math.BigDecimal;
import java.util.List;

public record Portability(String destination, List<String> eligible, List<String> ineligible,
                          BigDecimal eligibleAmountBrl) {
    public static Portability simulate(String destination, List<Investment> investments) {
        var eligible = investments.stream().filter(Investment::transferable).toList();
        var ineligible = investments.stream().filter(holding -> !holding.transferable()).toList();
        BigDecimal amount = eligible.stream().map(Investment::amountBrl).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Portability(destination, eligible.stream().map(Investment::ticker).toList(),
                ineligible.stream().map(Investment::ticker).toList(), amount);
    }
}
