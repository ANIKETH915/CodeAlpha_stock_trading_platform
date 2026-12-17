package com.tradeflow.analytics;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Observed-sample risk metrics; no annualization or forecast. */
public final class RiskMetrics {
    private RiskMetrics() {
    }

    public record Point(Instant time, BigDecimal value) {
    }

    public record Metrics(int samples, int comparableReturns, Double volatilityPercent,
                          Double sharpePerSample, Double maxDrawdownPercent) {
    }

    public static Metrics calculate(List<Point> points) {
        double peak = 0;
        double drawdown = 0;
        double mean = 0;
        double m2 = 0;
        int count = 0;
        Point previous = null;
        for (Point point : points) {
            double value = point.value().doubleValue();
            if (!Double.isFinite(value) || value <= 0) {
                throw new IllegalArgumentException("Equity must be positive and finite");
            }
            peak = Math.max(peak, value);
            drawdown = Math.max(drawdown, 100 * (peak - value) / peak);
            if (previous != null) {
                if (!point.time().isAfter(previous.time())) {
                    throw new IllegalArgumentException("Samples must be strictly ordered");
                }
                long seconds = Duration.between(previous.time(), point.time()).getSeconds();
                // Exclude outages and irregular intervals from per-sample statistics.
                if (seconds >= 180 && seconds <= 420) {
                    double change = value / previous.value().doubleValue() - 1;
                    count++;
                    double delta = change - mean;
                    mean += delta / count;
                    m2 += delta * (change - mean);
                }
            }
            previous = point;
        }
        Double volatility = null;
        Double sharpe = null;
        if (count >= 12) {
            double deviation = Math.sqrt(Math.max(0, m2 / (count - 1)));
            volatility = deviation * 100;
            if (deviation > 1e-12) {
                sharpe = mean / deviation;
            }
        }
        return new Metrics(points.size(), count, volatility, sharpe,
                points.size() >= 2 ? drawdown : null);
    }

    /** Transparent educational heuristic, not a calibrated risk probability. */
    public static Double score(double largestStockPercent, Metrics metrics) {
        if (metrics.volatilityPercent() == null || metrics.maxDrawdownPercent() == null) {
            return null;
        }
        double concentration = Math.min(100, Math.max(0, largestStockPercent));
        double drawdown = Math.min(100, metrics.maxDrawdownPercent() * 5);
        double volatility = Math.min(100, metrics.volatilityPercent() * 100);
        return 0.4 * concentration + 0.4 * drawdown + 0.2 * volatility;
    }
}
