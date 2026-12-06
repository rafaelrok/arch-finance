package org.archfinance.advisor.domain;

import java.util.UUID;

public record AdvisorQuery(String subject, UUID sessionId, String question, Action action) {
    public sealed interface Action permits Knowledge, Portfolio, Portability {}
    public record Knowledge() implements Action {}
    public record Portfolio(UUID consentId) implements Action {}
    public record Portability(UUID consentId, String destination) implements Action {}
}
