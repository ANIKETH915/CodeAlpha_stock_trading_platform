export function visibleBars(bars, count, offset = 0) {
    const size = Math.min(bars.length, Math.max(1, count));
    const start = Math.max(0, bars.length - size - Math.max(0, offset));
    return bars.slice(start, start + size);
}

export function priceDomain(bars, indicators = []) {
    const values = bars.flatMap((bar) => [bar.low, bar.high, ...indicators.map((key) => bar[key])])
        .filter((value) => value !== null && value !== undefined && Number.isFinite(Number(value)))
        .map(Number);

    if (!values.length) {
        return [0, 1];
    }

    const low = Math.min(...values);
    const high = Math.max(...values);
    const padding = Math.max((high - low) * 0.1, high * 0.0005, 0.01);
    return [Math.max(0, low - padding), high + padding];
}

// Break lines across unrecorded intervals and unavailable indicator values.
export function lineSegments(bars, key, intervalSeconds, x, y) {
    const segments = [];
    let segment = [];
    let previous = null;

    for (const bar of bars) {
        const time = Date.parse(bar.start);
        const value = bar[key];
        const valid = value !== null && value !== undefined && Number.isFinite(Number(value));

        if (!valid || (previous !== null && time - previous > intervalSeconds * 1000)) {
            if (segment.length) {
                segments.push(segment);
            }
            segment = [];
        }
        if (valid) {
            segment.push([x(bar), y(Number(value))]);
        }
        previous = time;
    }

    if (segment.length) {
        segments.push(segment);
    }
    return segments;
}
