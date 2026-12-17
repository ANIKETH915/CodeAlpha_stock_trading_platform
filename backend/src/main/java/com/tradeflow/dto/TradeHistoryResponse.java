package com.tradeflow.dto;

import java.util.List;

public record TradeHistoryResponse(List<TradeResponse> items, int page, int size,
                                   long totalElements, int totalPages) {}
