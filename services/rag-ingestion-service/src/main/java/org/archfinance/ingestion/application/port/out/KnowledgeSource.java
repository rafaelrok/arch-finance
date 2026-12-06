package org.archfinance.ingestion.application.port.out;

import java.util.List;
import org.archfinance.ingestion.domain.Regulation;

public interface KnowledgeSource {
    List<Regulation> load();
}
