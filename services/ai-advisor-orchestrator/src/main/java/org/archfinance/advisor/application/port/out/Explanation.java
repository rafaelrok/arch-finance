package org.archfinance.advisor.application.port.out;

import java.util.List;
import java.util.UUID;
import org.archfinance.advisor.domain.AdvisorAnswer.Source;

public interface Explanation {
    Explained explain(String subject, UUID sessionId, String safeQuestion);
    void clear(String subject, UUID sessionId);

    record Explained(String answer, List<Source> sources, boolean reprompted) {}
}
