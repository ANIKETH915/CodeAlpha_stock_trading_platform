package com.tradeflow.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PricePoint(Instant recordedAt, BigDecimal price) {
}
