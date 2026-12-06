package org.archfinance.ingestion.domain;

public record SeedResult(int documents, int chunks, String embeddingSpace) {}
