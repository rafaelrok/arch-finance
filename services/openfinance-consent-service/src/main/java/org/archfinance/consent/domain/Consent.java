package org.archfinance.consent.domain;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record Consent(UUID id, String subject, Set<Scope> scopes, Instant expiresAt, Instant revokedAt) {
    public enum Scope { INVESTMENTS_READ, PORTABILITY_SIMULATE }

    public Consent {
        scopes = Set.copyOf(scopes);
    }

    public boolean permits(String requester, Scope scope, Instant now) {
        return subject.equals(requester) && scopes.contains(scope)
                && revokedAt == null && expiresAt.isAfter(now);
    }
}
