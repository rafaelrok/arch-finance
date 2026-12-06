package org.archfinance.consent.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.archfinance.consent.domain.Consent.Scope;
import org.junit.jupiter.api.Test;

class ConsentTest {
    @Test
    void permitsOnlyTheOwnerRequestedScopeAndUnexpiredUnrevokedConsent() {
        var now = Instant.parse("2026-12-06T12:00:00Z");
        var id = UUID.randomUUID();
        var consent = new Consent(id, "alice", Set.of(Scope.INVESTMENTS_READ), now.plusSeconds(1), null);
        assertTrue(consent.permits("alice", Scope.INVESTMENTS_READ, now));
        assertFalse(consent.permits("bob", Scope.INVESTMENTS_READ, now));
        assertFalse(consent.permits("alice", Scope.PORTABILITY_SIMULATE, now));
        assertFalse(consent.permits("alice", Scope.INVESTMENTS_READ, now.plusSeconds(1)));
        assertFalse(new Consent(id, "alice", consent.scopes(), consent.expiresAt(), now)
                .permits("alice", Scope.INVESTMENTS_READ, now));
    }
}
