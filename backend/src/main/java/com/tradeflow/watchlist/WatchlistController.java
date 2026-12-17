package com.tradeflow.watchlist;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/watchlist")
public class WatchlistController {

    private final WatchlistService service;

    public WatchlistController(WatchlistService service) {
        this.service = service;
    }

    @GetMapping
    public WatchlistService.Snapshot list(Authentication authentication) {
        return service.list(authentication);
    }

    @PostMapping("/items/{symbol}")
    public Map<String, Boolean> add(Authentication authentication, @PathVariable String symbol) {
        service.addItem(authentication, symbol);
        return Map.of("ok", true);
    }

    @DeleteMapping("/items/{symbol}")
    public Map<String, Boolean> remove(Authentication authentication, @PathVariable String symbol) {
        service.removeItem(authentication, symbol);
        return Map.of("ok", true);
    }

    @PostMapping("/alerts")
    public Map<String, UUID> createAlert(Authentication authentication,
                                        @RequestBody WatchlistService.AlertRequest request) {
        return Map.of("id", service.createAlert(authentication, request));
    }

    @PostMapping("/alerts/{id}/acknowledge")
    public Map<String, Boolean> acknowledge(Authentication authentication, @PathVariable UUID id) {
        service.acknowledge(authentication, id);
        return Map.of("ok", true);
    }

    @DeleteMapping("/alerts/{id}")
    public Map<String, Boolean> removeAlert(Authentication authentication, @PathVariable UUID id) {
        service.removeAlert(authentication, id);
        return Map.of("ok", true);
    }
}
