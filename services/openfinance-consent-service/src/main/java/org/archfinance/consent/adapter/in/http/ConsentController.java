package org.archfinance.consent.adapter.in.http;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.archfinance.consent.application.port.in.ManageConsent;
import org.archfinance.consent.domain.Consent.Scope;
import org.archfinance.shared.ApiFailure;
import org.archfinance.shared.DemoAuth;
import org.archfinance.shared.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class ConsentController {
    private static final Logger LOG = LoggerFactory.getLogger(ConsentController.class);
    private final ManageConsent useCase;
    private final DemoAuth auth;

    public ConsentController(ManageConsent useCase, DemoAuth auth) {
        this.useCase = useCase;
        this.auth = auth;
    }

    @PostMapping("/consents")
    @ResponseStatus(HttpStatus.CREATED)
    Granted grant(@RequestHeader(value = "Authorization", required = false) String token, @RequestBody Grant request) {
        var consent = useCase.grant(auth.authenticate(token), request.scopes(), request.validMinutes());
        return RequestContext.withConsent(consent.id(), () -> {
            RequestContext.event(LOG, "consent.granted");
            return new Granted(consent.id(), consent.scopes(), consent.expiresAt());
        });
    }

    @DeleteMapping("/consents/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revoke(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable UUID id) {
        String subject = auth.authenticate(token);
        RequestContext.withConsent(id, () -> {
            if (!useCase.revoke(id, subject)) throw new ApiFailure(HttpStatus.NOT_FOUND, "Consentimento indisponível.");
            RequestContext.event(LOG, "consent.revoked");
            return null;
        });
    }

    @PostMapping("/internal/consents/{id}/authorize")
    Authorization authorize(@RequestHeader(DemoAuth.INTERNAL_KEY) String key,
            @RequestHeader(DemoAuth.SUBJECT) String caller, @PathVariable UUID id, @RequestBody Check request) {
        String subject = auth.internalSubject(key, caller);
        if (request.scope() == null) throw new IllegalArgumentException("Scope is required");
        return RequestContext.withConsent(id, () -> {
            boolean allowed = useCase.authorize(id, subject, request.scope());
            RequestContext.event(LOG, allowed ? "consent.authorized" : "consent.denied");
            if (!allowed) throw new ApiFailure(HttpStatus.FORBIDDEN, "Consentimento inválido para esta operação.");
            return new Authorization(true);
        });
    }

    record Grant(Set<Scope> scopes, long validMinutes) {}
    record Granted(UUID consentId, Set<Scope> scopes, Instant expiresAt) {}
    record Check(Scope scope) {}
    record Authorization(boolean allowed) {}
}
