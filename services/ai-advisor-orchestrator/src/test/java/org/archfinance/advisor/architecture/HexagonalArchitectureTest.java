package org.archfinance.advisor.architecture;

import org.archfinance.shared.test.HexagonalRules;
import org.junit.jupiter.api.Test;

class HexagonalArchitectureTest {
    @Test
    void enforcesBoundaries() {
        HexagonalRules.check("org.archfinance.advisor");
    }
}
