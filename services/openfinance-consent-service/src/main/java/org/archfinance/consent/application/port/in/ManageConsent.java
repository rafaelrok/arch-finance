package org.archfinance.consent.application.port.in;

import java.util.Set;
import java.util.UUID;
import org.archfinance.consent.domain.Consent;
import org.archfinance.consent.domain.Consent.Scope;

public interface ManageConsent {
    Consent grant(String subject, Set<Scope> scopes, long minutes);
    boolean authorize(UUID id, String subject, Scope scope);
    boolean revoke(UUID id, String subject);
}
