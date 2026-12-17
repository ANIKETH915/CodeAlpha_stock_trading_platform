package com.tradeflow.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record TradeRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9.\\-]{1,16}") String symbol,
        @NotNull @Min(1) @Max(1000000) Integer quantity) {}
