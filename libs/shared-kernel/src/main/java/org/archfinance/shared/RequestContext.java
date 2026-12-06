package org.archfinance.shared;

import java.util.UUID;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.MDC;

public record RequestContext(String traceId, UUID consentId) {
    public static final ScopedValue<RequestContext> CURRENT = ScopedValue.newInstance();

    public static <T> T withConsent(UUID consentId, Supplier<T> action) {
        return ScopedValue.where(CURRENT, new RequestContext(MDC.get("traceId"), consentId)).call(action::get);
    }

    public static void event(Logger logger, String event) {
        RequestContext context = CURRENT.get();
        var entry = logger.atInfo();
        if (context.traceId() != null && MDC.get("traceId") == null) {
            entry.addKeyValue("traceId", context.traceId());
        }
        if (context.consentId() != null) entry.addKeyValue("consentId", context.consentId().toString());
        entry.log(event);
    }
}
