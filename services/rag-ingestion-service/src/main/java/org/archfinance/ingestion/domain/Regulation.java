package org.archfinance.ingestion.domain;

import java.net.URI;
import java.time.LocalDate;
import java.util.Map;

public record Regulation(String regulation, String version, Status status, String category,
                         LocalDate effectiveDate, URI source, String text) {
    public enum Status { ACTIVE, ARCHIVED }

    public Regulation {
        if (regulation.isBlank() || version.isBlank() || category.isBlank() || text.isBlank()) {
            throw new IllegalArgumentException("Normative metadata and content are required");
        }
        if (!"https".equals(source.getScheme()) || source.getHost() == null) {
            throw new IllegalArgumentException("Normative source must be an HTTPS URL");
        }
    }

    public Map<String, String> metadata() {
        return Map.of("domain", "OPEN_FINANCE", "status", status.name(),
                "regulation", regulation, "version", version, "category", category,
                "effective_date", effectiveDate.toString(), "source", source.toString());
    }
}
