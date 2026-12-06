package org.archfinance.advisor.application.port.in;

import java.util.UUID;
import org.archfinance.advisor.domain.AdvisorAnswer;
import org.archfinance.advisor.domain.AdvisorQuery;

public interface AskAdvisor {
    AdvisorAnswer ask(AdvisorQuery query);
    void clear(String subject, UUID sessionId);
}
