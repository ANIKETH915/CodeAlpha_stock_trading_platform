package com.tradeflow.dto;

import java.math.BigDecimal;

public record TradeExecutionResponse(TradeResponse trade, BigDecimal cashBalance, String currency) {}
