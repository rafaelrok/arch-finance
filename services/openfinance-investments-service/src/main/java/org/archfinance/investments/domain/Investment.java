package org.archfinance.investments.domain;

import java.math.BigDecimal;

public record Investment(String ticker, BigDecimal quantity, BigDecimal amountBrl, boolean transferable) {}
