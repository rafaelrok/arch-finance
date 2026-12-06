package org.archfinance.investments.adapter.in.http;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import org.archfinance.investments.application.port.in.ReadInvestments;
import org.archfinance.investments.domain.Investment;
import org.archfinance.investments.domain.Portability;
import org.archfinance.shared.DemoAuth;
import org.archfinance.shared.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/investments")
public class InvestmentsController {
    private static final Logger LOG = LoggerFactory.getLogger(InvestmentsController.class);
    private final ReadInvestments useCase;
    private final DemoAuth auth;

    public InvestmentsController(ReadInvestments useCase, DemoAuth auth) {
        this.useCase = useCase;
        this.auth = auth;
    }

    @GetMapping("/{consentId}")
    Portfolio portfolio(@PathVariable UUID consentId, @RequestHeader(DemoAuth.INTERNAL_KEY) String key,
            @RequestHeader(DemoAuth.SUBJECT) String caller) {
        String subject = auth.internalSubject(key, caller);
        return audited(consentId, () -> new Portfolio(useCase.portfolio(subject)));
    }

    @GetMapping("/{consentId}/portability")
    Portability simulate(@PathVariable UUID consentId, @RequestHeader(DemoAuth.INTERNAL_KEY) String key,
            @RequestHeader(DemoAuth.SUBJECT) String caller, @RequestParam String destination) {
        String subject = auth.internalSubject(key, caller);
        return audited(consentId, () -> useCase.simulate(subject, destination));
    }

    private <T> T audited(UUID consentId, Supplier<T> action) {
        return RequestContext.withConsent(consentId, () -> {
            T result = action.get();
            RequestContext.event(LOG, "investments.read");
            return result;
        });
    }

    record Portfolio(List<Investment> positions) {}
}
