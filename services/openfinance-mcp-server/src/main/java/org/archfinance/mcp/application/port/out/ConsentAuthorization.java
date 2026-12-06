package org.archfinance.mcp.application.port.out;

import org.archfinance.mcp.domain.ToolAccess;
import org.archfinance.mcp.domain.ToolAccess.Scope;

@FunctionalInterface
public interface ConsentAuthorization {
    void require(ToolAccess access, Scope scope);
}
