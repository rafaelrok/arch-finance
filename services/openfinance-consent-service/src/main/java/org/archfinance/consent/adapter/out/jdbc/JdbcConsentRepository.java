package org.archfinance.consent.adapter.out.jdbc;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.archfinance.consent.application.port.out.ConsentRepository;
import org.archfinance.consent.domain.Consent;
import org.archfinance.consent.domain.Consent.Scope;
import org.springframework.jdbc.core.simple.JdbcClient;

public record JdbcConsentRepository(JdbcClient jdbc) implements ConsentRepository {
    @Override
    public void insert(Consent consent) {
        jdbc.sql("insert into consents (id, subject, scopes, expires_at) values (?, ?, ?, ?)")
                .params(consent.id(), consent.subject(),
                        consent.scopes().stream().map(Scope::name).sorted().collect(Collectors.joining(",")),
                        consent.expiresAt().atOffset(ZoneOffset.UTC)).update();
    }

    @Override
    public Optional<Consent> find(UUID id) {
        return jdbc.sql("select id, subject, scopes, expires_at, revoked_at from consents where id = ?")
                .param(id).query((rs, row) -> {
                    var scopes = Arrays.stream(rs.getString("scopes").split(","))
                            .map(Scope::valueOf).collect(Collectors.toUnmodifiableSet());
                    var revoked = rs.getObject("revoked_at", OffsetDateTime.class);
                    return new Consent(id, rs.getString("subject"), scopes,
                            rs.getObject("expires_at", OffsetDateTime.class).toInstant(),
                            revoked == null ? null : revoked.toInstant());
                }).optional();
    }

    @Override
    public boolean revoke(UUID id, String subject, Instant now) {
        return jdbc.sql("update consents set revoked_at = coalesce(revoked_at, ?) where id = ? and subject = ?")
                .params(now.atOffset(ZoneOffset.UTC), id, subject).update() == 1;
    }
}
