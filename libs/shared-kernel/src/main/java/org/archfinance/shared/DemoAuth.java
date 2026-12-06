package org.archfinance.shared;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.http.HttpStatus;

public final class DemoAuth {
    public static final String INTERNAL_KEY = "X-Internal-Key";
    public static final String SUBJECT = "X-Arch-Subject";

    private final String alice;
    private final String bob;
    private final String internal;

    public DemoAuth(String alice, String bob, String internal) {
        if (alice.isBlank() || bob.isBlank() || internal.isBlank()
                || alice.equals(bob) || alice.equals(internal) || bob.equals(internal)) {
            throw new IllegalArgumentException("Use three distinct non-empty credentials");
        }
        this.alice = "Bearer " + alice;
        this.bob = "Bearer " + bob;
        this.internal = internal;
    }

    public String authenticate(String authorization) {
        if (matches(alice, authorization)) return "alice";
        if (matches(bob, authorization)) return "bob";
        throw new ApiFailure(HttpStatus.UNAUTHORIZED, "Credencial de demonstração inválida.");
    }

    public String internalSubject(String key, String subject) {
        requireInternal(key);
        if (!"alice".equals(subject) && !"bob".equals(subject)) {
            throw new ApiFailure(HttpStatus.FORBIDDEN, "Identidade interna inválida.");
        }
        return subject;
    }

    public void requireInternal(String key) {
        if (!matches(internal, key)) {
            throw new ApiFailure(HttpStatus.FORBIDDEN, "Acesso interno negado.");
        }
    }

    public String internalKey() {
        return internal;
    }

    private static boolean matches(String expected, String actual) {
        return actual != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }
}
