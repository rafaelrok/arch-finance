package org.archfinance.mcp.domain;

import java.util.UUID;

public record ToolAccess(UUID consentId, String subject) {
    public enum Scope { INVESTMENTS_READ, PORTABILITY_SIMULATE }
}
