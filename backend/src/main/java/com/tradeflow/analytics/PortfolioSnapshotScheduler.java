package com.tradeflow.analytics;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Profile("!test & !postgres-test")
@ConditionalOnProperty(name = "tradeflow.simulation.enabled", havingValue = "true")
public class PortfolioSnapshotScheduler {
    private final PortfolioSnapshots snapshots;

    public PortfolioSnapshotScheduler(PortfolioSnapshots snapshots) {
        this.snapshots = snapshots;
    }

    @Scheduled(initialDelay = 20000, fixedRate = 300000)
    public void capture() {
        snapshots.capture(Instant.now());
    }
}
