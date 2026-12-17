package com.tradeflow.config;

import com.tradeflow.market.MarketStreamHandler;
import com.tradeflow.orders.ConditionalOrderProcessor;
import com.tradeflow.service.MarketSimulationService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@Profile("!test & !postgres-test")
@ConditionalOnProperty(name = "tradeflow.simulation.enabled", havingValue = "true")
public class MarketSimulationScheduler {

    private final MarketSimulationService simulation;
    private final MarketStreamHandler stream;
    private final ConditionalOrderProcessor orders;

    public MarketSimulationScheduler(MarketSimulationService simulation, MarketStreamHandler stream,
                                     ConditionalOrderProcessor orders) {
        this.simulation = simulation;
        this.stream = stream;
        this.orders = orders;
    }

    @Scheduled(initialDelay = 10000, fixedDelay = 60000)
    public void updateMarket() {
        // The proxied transactional service commits before returning.
        int updated = simulation.advance(Instant.now());
        int completed = 0;
        try {
            completed = orders.processPending();
        } finally {
            if (updated > 0 || completed > 0) {
                stream.publishUpdate();
            }
        }
    }
}
