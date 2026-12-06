package org.archfinance.investments.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class PortabilityTest {
    @Test
    void addsExactDecimalAmountsOnlyForEligiblePositions() {
        var result = Portability.simulate("DEMO_A", List.of(
                new Investment("A", BigDecimal.ONE, new BigDecimal("0.10"), true),
                new Investment("B", BigDecimal.ONE, new BigDecimal("0.20"), true),
                new Investment("C", BigDecimal.ONE, new BigDecimal("10000.00"), false)));
        assertEquals(List.of("A", "B"), result.eligible());
        assertEquals(List.of("C"), result.ineligible());
        assertEquals(new BigDecimal("0.30"), result.eligibleAmountBrl());
    }
}
