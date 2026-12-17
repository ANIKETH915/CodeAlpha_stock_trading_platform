package com.tradeflow.analytics;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/portfolio/analytics")
public class PortfolioAnalyticsController {
    private final PortfolioAnalyticsService service;

    public PortfolioAnalyticsController(PortfolioAnalyticsService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<PortfolioAnalyticsService.Analytics> analytics(
            @AuthenticationPrincipal Jwt jwt, @RequestParam(defaultValue = "7D") String range) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(service.analytics(UUID.fromString(jwt.getSubject()), range));
    }

    @GetMapping("/export")
    public ResponseEntity<String> export(@AuthenticationPrincipal Jwt jwt,
            @RequestParam String report, @RequestParam(defaultValue = "7D") String range) {
        var file = service.exportReport(UUID.fromString(jwt.getSubject()), report, range);
        var builder = ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=tradeflow-" + report + ".csv");
        if (file.truncated()) {
            builder.header("X-TradeFlow-Truncated", "true");
        }
        return builder.body(file.csv());
    }
}
