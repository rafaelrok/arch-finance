package org.archfinance.advisor.application.service;

import java.util.UUID;
import org.archfinance.advisor.application.port.in.AskAdvisor;
import org.archfinance.advisor.application.port.out.Explanation;
import org.archfinance.advisor.application.port.out.FinancialTools;
import org.archfinance.advisor.application.port.out.QuestionPolicy;
import org.archfinance.advisor.domain.AdvisorAnswer;
import org.archfinance.advisor.domain.AdvisorQuery;
import org.archfinance.advisor.domain.AdvisorQuery.Knowledge;
import org.archfinance.advisor.domain.AdvisorQuery.Portability;
import org.archfinance.advisor.domain.AdvisorQuery.Portfolio;
import org.archfinance.shared.InvestmentSnapshot;

public record AdvisorService(QuestionPolicy inputPolicy, FinancialTools tools, Explanation explanation)
        implements AskAdvisor {
    @Override
    public AdvisorAnswer ask(AdvisorQuery query) {
        String question = inputPolicy.sanitize(query.question());
        InvestmentSnapshot data = switch (query.action()) {
            case Knowledge ignored -> null;
            case Portfolio(var id) -> tools.portfolio(query.subject(), id);
            case Portability(var id, var destination) -> tools.simulate(query.subject(), id, destination);
        };
        var result = explanation.explain(query.subject(), query.sessionId(), question);
        return new AdvisorAnswer(result.answer(), result.sources(), data, result.reprompted());
    }

    @Override
    public void clear(String subject, UUID sessionId) {
        explanation.clear(subject, sessionId);
    }
}
