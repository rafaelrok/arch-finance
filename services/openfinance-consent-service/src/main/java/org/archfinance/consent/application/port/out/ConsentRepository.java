package org.archfinance.consent.application.port.out;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.archfinance.consent.domain.Consent;

public interface ConsentRepository {
    void insert(Consent consent);
    Optional<Consent> find(UUID id);
    boolean revoke(UUID id, String subject, Instant now);
}
