package org.archfinance.ingestion.application.port.out;

import java.util.List;
import org.archfinance.ingestion.domain.SeedResult;
import org.archfinance.ingestion.domain.Regulation;

public interface KnowledgeIndex {
    SeedResult replace(List<Regulation> documents);
}
