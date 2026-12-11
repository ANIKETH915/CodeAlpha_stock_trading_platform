package com.tradeflow.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TraderResponse(UUID id, String displayName, String email,
                             BigDecimal cashBalance, String currency) {}
