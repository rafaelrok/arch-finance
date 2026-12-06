package org.archfinance.ingestion.application.port.in;

import org.archfinance.ingestion.domain.SeedResult;

public interface SeedKnowledge {
    SeedResult seed();
}
