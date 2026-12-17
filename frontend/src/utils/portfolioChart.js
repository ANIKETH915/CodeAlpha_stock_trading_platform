// Real timestamps determine horizontal spacing. Break lines across long recording gaps.
export function portfolioPlot(history) {
    const samples = history.map(sample => ({
        time: Date.parse(sample.capturedAt),
        value: sample.netWorth == null ? NaN : Number(sample.netWorth),
    })).filter(sample => Number.isFinite(sample.time) && Number.isFinite(sample.value))
        .sort((a, b) => a.time - b.time);
    if (!samples.length) return null;
    const first = samples[0].time;
    const last = samples.at(-1).time;
    const values = samples.map(sample => sample.value);
    const low = Math.min(...values);
    const high = Math.max(...values);
    const padding = Math.max((high - low) * 0.12, Math.abs(high) * 0.0005, 1);
    const min = low - padding;
    const max = high + padding;
    const points = samples.map(sample => ({
        ...sample,
        x: 12 + (last === first ? 0.5 : (sample.time - first) / (last - first)) * 616,
        y: 12 + (max - sample.value) / (max - min) * 196,
    }));
    const path = points.map((point, index) => {
        const gap = index === 0 || point.time - points[index - 1].time > 15 * 60 * 1000;
        return `${gap ? 'M' : 'L'}${point.x.toFixed(2)},${point.y.toFixed(2)}`;
    }).join(' ');
    return { points, path, min, max, first, last };
}
