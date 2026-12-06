package org.archfinance.advisor.adapter.in.http;

import java.util.UUID;
import org.archfinance.advisor.application.port.in.AskAdvisor;
import org.archfinance.advisor.application.port.out.QuestionPolicy;
import org.archfinance.advisor.domain.AdvisorAnswer;
import org.archfinance.advisor.domain.AdvisorQuery;
import org.archfinance.advisor.domain.AdvisorQuery.Action;
import org.archfinance.shared.ApiFailure;
import org.archfinance.shared.DemoAuth;
import org.archfinance.shared.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/advisor")
public record AdvisorController(AskAdvisor useCase, DemoAuth auth) {
    private static final Logger LOG = LoggerFactory.getLogger(AdvisorController.class);

    @PostMapping("/query")
    AdvisorAnswer query(@RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody Query request) {
        String subject = auth.authenticate(token);
        if (request.sessionId() == null || request.operation() == null) {
            throw new IllegalArgumentException("Session and operation are required");
        }
        Action action = switch (request.operation()) {
            case KNOWLEDGE -> new AdvisorQuery.Knowledge();
            case PORTFOLIO -> new AdvisorQuery.Portfolio(requireConsent(request.consentId()));
            case SIMULATE_PORTABILITY -> {
                if (!"DEMO_A".equals(request.destination()) && !"DEMO_B".equals(request.destination())) {
                    throw new IllegalArgumentException("Unknown destination");
                }
                yield new AdvisorQuery.Portability(requireConsent(request.consentId()), request.destination());
            }
        };
        return RequestContext.withConsent(request.operation() == Operation.KNOWLEDGE ? null : request.consentId(), () -> {
            try {
                var answer = useCase.ask(new AdvisorQuery(subject, request.sessionId(), request.question(), action));
                RequestContext.event(LOG, answer.reprompted() ? "advisor.reprompted" : "advisor.completed");
                return answer;
            } catch (QuestionPolicy.Rejected rejected) {
                RequestContext.event(LOG, "advisor.input.rejected");
                throw new ApiFailure(HttpStatus.UNPROCESSABLE_ENTITY, "Pergunta bloqueada pelas regras de segurança.");
            }
        });
    }

    @DeleteMapping("/sessions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void clear(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable UUID id) {
        useCase.clear(auth.authenticate(token), id);
    }

    private static UUID requireConsent(UUID id) {
        if (id == null) throw new IllegalArgumentException("Consent is required");
        return id;
    }

    enum Operation { KNOWLEDGE, PORTFOLIO, SIMULATE_PORTABILITY }
    record Query(UUID sessionId, String question, Operation operation, UUID consentId, String destination) {}
}
