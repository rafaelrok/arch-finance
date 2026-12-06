package org.archfinance.advisor.application.port.out;

public interface QuestionPolicy {
    String sanitize(String question);

    final class Rejected extends RuntimeException {}
}
