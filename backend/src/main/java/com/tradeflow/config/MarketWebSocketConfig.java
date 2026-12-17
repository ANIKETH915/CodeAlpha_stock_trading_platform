package com.tradeflow.config;

import com.tradeflow.market.MarketStreamHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import java.net.URI;
import java.util.Arrays;

@Configuration(proxyBeanMethods = false)
@EnableWebSocket
public class MarketWebSocketConfig implements WebSocketConfigurer {

    private final MarketStreamHandler stream;
    private final String[] allowedOrigins;

    public MarketWebSocketConfig(
            MarketStreamHandler stream,
            @Value("${tradeflow.market.allowed-origins:http://localhost:5173,http://127.0.0.1:5173}")
            String origins
    ) {
        this.stream = stream;
        this.allowedOrigins = Arrays.stream(origins.split(","))
                .map(String::strip)
                .filter(origin -> !origin.isEmpty())
                .map(MarketWebSocketConfig::validateOrigin)
                .distinct()
                .toArray(String[]::new);
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(stream, "/api/v1/market/stream")
                .setAllowedOrigins(allowedOrigins);
    }

    private static String validateOrigin(String origin) {
        URI uri = URI.create(origin);
        if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null
                || !uri.getPath().isEmpty()) {
            throw new IllegalArgumentException("Invalid market WebSocket origin");
        }
        return origin;
    }
}
