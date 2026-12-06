package org.archfinance.ingestion.adapter.in.http;

import org.archfinance.ingestion.application.port.in.SeedKnowledge;
import org.archfinance.ingestion.domain.SeedResult;
import org.archfinance.shared.DemoAuth;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public record IngestionController(SeedKnowledge useCase, DemoAuth auth) {
    @PostMapping("/internal/knowledge/seed")
    SeedResult seed(@RequestHeader(DemoAuth.INTERNAL_KEY) String key) {
        auth.requireInternal(key);
        return useCase.seed();
    }
}
