package com.tradeflow.controller;

import com.tradeflow.analytics.MarketChart;
import com.tradeflow.dto.PriceHistoryResponse;
import com.tradeflow.service.PriceHistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/market/stocks/{symbol}/history")
public class PriceHistoryController {

    private final PriceHistoryService service;

    public PriceHistoryController(PriceHistoryService service) {
        this.service = service;
    }

    @GetMapping(params = "!interval")
    public PriceHistoryResponse history(
            @PathVariable String symbol,
            @RequestParam(defaultValue = "1D") String range
    ) {
        return service.getHistory(symbol, range);
    }

    /** The original raw-history contract remains available without interval. */
    @GetMapping(params = "interval")
    public MarketChart.Response chart(
            @PathVariable String symbol,
            @RequestParam(defaultValue = "1D") String range,
            @RequestParam String interval
    ) {
        if (!Set.of("1H", "1D", "7D").contains(range)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid range");
        }
        if (!Set.of("5M", "15M", "30M", "1H").contains(interval)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid interval");
        }
        return MarketChart.build(service.getHistory(symbol, "7D"), range, interval, Instant.now());
    }
}
