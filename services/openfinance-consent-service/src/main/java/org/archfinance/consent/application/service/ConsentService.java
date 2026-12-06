package org.archfinance.consent.application.service;

import java.time.Clock;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import org.archfinance.consent.application.port.in.ManageConsent;
import org.archfinance.consent.application.port.out.ConsentRepository;
import org.archfinance.consent.domain.Consent;
import org.archfinance.consent.domain.Consent.Scope;

public record ConsentService(ConsentRepository repository, Clock clock) implements ManageConsent {
    @Override
    public Consent grant(String subject, Set<Scope> scopes, long minutes) {
        if (scopes == null || scopes.isEmpty() || minutes < 1 || minutes > 1440) {
            throw new IllegalArgumentException("Invalid consent scope or duration");
        }
        var consent = new Consent(UUID.randomUUID(), subject, scopes,
                clock.instant().plus(Duration.ofMinutes(minutes)), null);
        repository.insert(consent);
        return consent;
    }

    @Override
    public boolean authorize(UUID id, String subject, Scope scope) {
        return repository.find(id).filter(consent -> consent.permits(subject, scope, clock.instant())).isPresent();
    }

    @Override
    public boolean revoke(UUID id, String subject) {
        return repository.revoke(id, subject, clock.instant());
    }
}
