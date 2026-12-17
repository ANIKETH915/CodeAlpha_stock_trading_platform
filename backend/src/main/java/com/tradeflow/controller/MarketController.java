package com.tradeflow.controller;

import com.tradeflow.dto.StockQuoteResponse;
import com.tradeflow.service.StockQuoteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/market/stocks")
public class MarketController {
    private final StockQuoteService service;

    public MarketController(StockQuoteService service) {
        this.service = service;
    }

    @GetMapping
    public List<StockQuoteResponse> listStocks() {
        return service.listQuotes();
    }

    @GetMapping("/{symbol}")
    public StockQuoteResponse getStock(@PathVariable String symbol) {
        return service.getQuote(symbol);
    }
}
