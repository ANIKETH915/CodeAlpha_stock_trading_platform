import { useEffect, useRef, useState } from 'react';

import { dateTime, inr } from '../utils/format.js';
import { lineSegments, priceDomain, visibleBars } from '../utils/terminalChart.js';

const INDICATORS = [
    { key: 'sma20', label: 'SMA 20', color: 'var(--chart-sma20)' },
    { key: 'sma50', label: 'SMA 50', color: 'var(--chart-sma50)' },
    { key: 'ema20', label: 'EMA 20', color: 'var(--chart-ema20)' },
];

function Series({ bars, field, interval, x, y, color }) {
    const segments = lineSegments(bars, field, interval, x, y);

    return segments.map((segment, index) => (
        segment.length === 1 ? (
            <circle
                key={index}
                cx={segment[0][0]}
                cy={segment[0][1]}
                r="2.5"
                fill={color}
            />
        ) : (
            <polyline
                key={index}
                points={segment.map(([px, py]) => `${px},${py}`).join(' ')}
                fill="none"
                stroke={color}
                strokeWidth="1.6"
                strokeLinejoin="round"
            />
        )
    ));
}

function Candle({ bar, x, y, width }) {
    const color = Number(bar.close) >= Number(bar.open)
        ? 'var(--good)'
        : 'var(--bad)';
    const top = Math.min(y(bar.open), y(bar.close));
    const height = Math.max(2, Math.abs(y(bar.open) - y(bar.close)));

    return (
        <g opacity={bar.forming ? 0.72 : 1}>
            <line
                x1={x}
                x2={x}
                y1={y(bar.high)}
                y2={y(bar.low)}
                stroke={color}
                strokeWidth="1.35"
            />
            <rect
                x={x - width / 2}
                y={top}
                width={width}
                height={height}
                rx="1"
                fill={color}
            />
        </g>
    );
}

function computePlotHeight(containerWidth, viewportHeight, showRsi) {
    if (containerWidth < 540) {
        return 240;
    }
    if (viewportHeight >= 980) {
        return showRsi ? 360 : 420;
    }
    if (viewportHeight >= 840) {
        return showRsi ? 305 : 355;
    }
    return showRsi ? 245 : 295;
}

function PriceReadout({ bar, activeIndicators }) {
    return (
        <div
            className="flex flex-wrap items-center justify-between gap-2 border-b border-rule py-2 text-xs tabular-nums"
            aria-live="off"
        >
            <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
                <span className="font-medium text-ink">
                    {dateTime(bar.start)}
                </span>
                <span className="rounded border border-rule bg-raised px-1.5 py-0.5 text-[10px] font-medium text-secondary">
                    {bar.forming ? 'Forming candle' : 'Observed bucket'}
                </span>
                <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-secondary">
                    {['open', 'high', 'low', 'close'].map((key) => (
                        <span key={key}>
                            {key[0].toUpperCase()}{' '}
                            <b className="font-semibold text-ink">{inr(bar[key])}</b>
                        </span>
                    ))}
                    <span>
                        Samples <b className="font-semibold text-ink">{bar.sampleCount}</b>
                    </span>
                </div>
            </div>

            {activeIndicators.length > 0 && (
                <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
                    {activeIndicators.map(({ key, color, label }) => (
                        <span key={key} className="inline-flex items-center gap-1.5 text-[11px]" style={{ color }}>
                            <span
                                className="inline-block h-2 w-2 rounded-full"
                                style={{ backgroundColor: color }}
                                aria-hidden="true"
                            />
                            <span>
                                {label}: {bar[key] == null ? 'Warming up' : inr(bar[key])}
                            </span>
                        </span>
                    ))}
                </div>
            )}
        </div>
    );
}

export default function TerminalPlot({ result, mode, enabled, showRsi }) {
    const root = useRef(null);
    const [width, setWidth] = useState(640);
    const [viewportHeight, setViewportHeight] = useState(() => window.innerHeight || 900);
    const [count, setCount] = useState(80);
    const [offset, setOffset] = useState(0);
    const [cursor, setCursor] = useState(null);

    useEffect(() => {
        if (!root.current) {
            return undefined;
        }
        const element = root.current;
        const measure = () => {
            setWidth(Math.max(240, Math.floor(element.clientWidth)));
            setViewportHeight(window.innerHeight || 900);
        };
        measure();
        const observer = new ResizeObserver(measure);
        observer.observe(element);
        window.addEventListener('resize', measure);
        return () => {
            observer.disconnect();
            window.removeEventListener('resize', measure);
        };
    }, []);

    const maxOffset = Math.max(0, result.bars.length - count);
    const safeOffset = Math.min(offset, maxOffset);
    const bars = visibleBars(result.bars, count, safeOffset);
    const interval = result.intervalSeconds;
    const selected = bars.find((bar) => bar.start === cursor) ?? bars.at(-1);
    const activeIndicators = INDICATORS.filter((indicator) => enabled.includes(indicator.key));
    const [low, high] = priceDomain(bars, enabled);
    const plotHeight = computePlotHeight(width, viewportHeight, showRsi);
    const left = 9;
    const right = width - 92;
    const first = Date.parse(bars[0]?.start);
    const last = Date.parse(bars.at(-1)?.start);
    const duration = Math.max(interval * 1000, last - first + interval * 1000);
    const x = (bar) => left + ((Date.parse(bar.start) - first + interval * 500) / duration)
        * (right - left);
    const y = (value) => 12 + (1 - (Number(value) - low) / (high - low)) * (plotHeight - 24);
    const slotWidth = (right - left) * interval * 1000 / duration;
    const candleWidth = Math.max(1.2, Math.min(13, slotWidth * 0.64));
    const ticks = Array.from({ length: 5 }, (_, index) => high - (high - low) * index / 4);
    const rsiY = (value) => 7 + (100 - value) * 0.88;
    const hasRsi = bars.some((bar) => bar.rsi14 != null);

    function selectBar(event) {
        const bounds = event.currentTarget.getBoundingClientRect();
        const position = (event.clientX - bounds.left) / bounds.width * width;
        const nearest = bars.reduce((best, bar) => (
            Math.abs(x(bar) - position) < Math.abs(x(best) - position) ? bar : best
        ), bars[0]);
        setCursor(nearest.start);
    }

    return (
        <div className="terminal-plot mx-4 mb-2.5 min-w-0" ref={root}>
            {!selected ? (
                <div className="my-3 flex min-h-[260px] flex-col items-center justify-center rounded-md border border-dashed border-rule bg-canvas/50 px-4 py-8 text-center">
                    <strong className="text-sm font-semibold text-ink">
                        Insufficient recorded history in this range
                    </strong>
                    <p className="mt-1.5 max-w-md text-xs leading-relaxed text-secondary">
                        No simulated candles were recorded for this window yet. Try switching to{' '}
                        <strong className="text-ink">1D</strong> or <strong className="text-ink">7D</strong>,
                        choosing a shorter candle interval, or waiting for the next simulator tick.
                    </p>
                </div>
            ) : (
                <>
                    <PriceReadout bar={selected} activeIndicators={activeIndicators} />
                    <div className="mt-2 overflow-hidden rounded-md border border-rule/80 bg-canvas/55 px-1 pt-1">
                        <svg
                            className="terminal-svg"
                            viewBox={`0 0 ${width} ${plotHeight}`}
                            role="img"
                            aria-label={mode === 'candles'
                                ? 'Recorded simulated OHLC candles'
                                : 'Recorded simulated closing prices'}
                            onPointerMove={selectBar}
                            onPointerLeave={() => setCursor(null)}
                        >
                            {ticks.map((value, index) => (
                                <g key={index}>
                                    <line
                                        x1={left}
                                        x2={right}
                                        y1={y(value)}
                                        y2={y(value)}
                                        className="terminal-grid"
                                        strokeOpacity="0.5"
                                        strokeDasharray="2 4"
                                    />
                                    <text x={right + 6} y={y(value) + 3.5} className="terminal-axis">
                                        {inr(value)}
                                    </text>
                                </g>
                            ))}
                            {mode === 'candles' ? bars.map((bar) => (
                                <Candle
                                    key={bar.start}
                                    bar={bar}
                                    x={x(bar)}
                                    y={y}
                                    width={candleWidth}
                                />
                            )) : (
                                <Series
                                    bars={bars}
                                    field="close"
                                    interval={interval}
                                    x={x}
                                    y={y}
                                    color="var(--accent)"
                                />
                            )}
                            {activeIndicators.map(({ key, color }) => (
                                <Series
                                    key={key}
                                    bars={bars}
                                    field={key}
                                    interval={interval}
                                    x={x}
                                    y={y}
                                    color={color}
                                />
                            ))}
                            <line
                                x1={x(selected)}
                                x2={x(selected)}
                                y1="0"
                                y2={plotHeight}
                                className="terminal-crosshair"
                            />
                            <line
                                x1={left}
                                x2={right}
                                y1={y(selected.close)}
                                y2={y(selected.close)}
                                className="terminal-crosshair"
                            />
                            <circle
                                cx={x(selected)}
                                cy={y(selected.close)}
                                r="3.5"
                                fill="var(--accent)"
                            />
                            <rect
                                x={right + 3}
                                y={Math.max(2, Math.min(plotHeight - 18, y(selected.close) - 8))}
                                width="94"
                                height="16"
                                rx="3"
                                fill="var(--accent)"
                            />
                            <text
                                x={right + 7}
                                y={Math.max(13, Math.min(plotHeight - 7, y(selected.close) + 3.5))}
                                fill="var(--accent-ink)"
                                fontSize="9"
                                fontWeight="600"
                                fontFamily="ui-monospace, monospace"
                            >
                                {inr(selected.close)}
                            </text>
                        </svg>
                    </div>
                    <div className="terminal-time-axis flex justify-between gap-2 py-1.5 text-[11px] text-secondary">
                        <span>{dateTime(bars[0].start)}</span>
                        <span>{dateTime(bars.at(-1).start)}</span>
                    </div>
                    {showRsi && (
                        <div className="terminal-rsi mt-2 border-t border-rule pt-2.5">
                            <div className="terminal-rsi-heading flex items-center justify-between gap-2 text-xs">
                                <span>
                                    <strong>RSI 14</strong>
                                    <span className="ml-2 text-[11px] font-normal text-secondary">
                                        0–100 momentum (30 oversold / 70 overbought)
                                    </span>
                                </span>
                                <span className="font-semibold tabular-nums">
                                    {selected.rsi14 == null
                                        ? 'Needs 15 observed candles'
                                        : Number(selected.rsi14).toFixed(2)}
                                </span>
                            </div>
                            {hasRsi ? (
                                <svg
                                    className="terminal-svg mt-1"
                                    viewBox={`0 0 ${width} 102`}
                                    role="img"
                                    aria-label="RSI, scale zero to one hundred"
                                    onPointerMove={selectBar}
                                    onPointerLeave={() => setCursor(null)}
                                >
                                    {[0, 30, 70, 100].map((value) => (
                                        <g key={value}>
                                            <line
                                                x1={left}
                                                x2={right}
                                                y1={rsiY(value)}
                                                y2={rsiY(value)}
                                                className="terminal-grid"
                                            />
                                            <text
                                                x={right + 6}
                                                y={rsiY(value) + 4}
                                                className="terminal-axis"
                                            >
                                                {value}
                                            </text>
                                        </g>
                                    ))}
                                    <Series
                                        bars={bars}
                                        field="rsi14"
                                        interval={interval}
                                        x={x}
                                        y={rsiY}
                                        color="var(--chart-rsi)"
                                    />
                                    <line
                                        x1={x(selected)}
                                        x2={x(selected)}
                                        y1="0"
                                        y2="102"
                                        className="terminal-crosshair"
                                    />
                                </svg>
                            ) : (
                                <p className="py-2 text-xs text-secondary">
                                    Not enough recorded candles yet for RSI 14. Try a shorter candle interval.
                                </p>
                            )}
                        </div>
                    )}
                    <div className="mt-1.5 grid gap-2 border-t border-rule pt-2 text-[11px] text-secondary min-[721px]:grid-cols-[auto_minmax(0,1fr)_minmax(0,1fr)] min-[721px]:items-center">
                        <label className="inline-flex items-center gap-2">
                            <span>Visible candles</span>
                            <select
                                value={count}
                                onChange={(event) => {
                                    setCount(Number(event.target.value));
                                    setOffset(0);
                                    setCursor(null);
                                }}
                                className="rounded border border-rule bg-canvas px-2 py-1 text-xs text-ink"
                            >
                                {[30, 80, 160, 320, 2500].map((size) => (
                                    <option key={size} value={size}>
                                        {size === 2500 ? 'All' : size}
                                    </option>
                                ))}
                            </select>
                        </label>
                        <label className="flex min-w-0 items-center gap-2">
                            <span className="shrink-0">Browse history</span>
                            <input
                                type="range"
                                min="0"
                                max={maxOffset}
                                value={maxOffset - safeOffset}
                                aria-valuetext={`Showing ending at candle ${bars.at(-1)?.start ? dateTime(bars.at(-1).start) : ''}`}
                                disabled={!maxOffset}
                                className="min-w-0 flex-1 accent-[var(--accent)]"
                                onChange={(event) => {
                                    setOffset(maxOffset - Number(event.target.value));
                                    setCursor(null);
                                }}
                            />
                        </label>
                        <label className="flex min-w-0 items-center gap-2">
                            <span className="shrink-0">Inspect candle</span>
                            <input
                                type="range"
                                min="0"
                                max={bars.length - 1}
                                value={bars.indexOf(selected)}
                                aria-valuetext={selected ? `${dateTime(selected.start)}, close ${inr(selected.close)}` : undefined}
                                disabled={bars.length < 2}
                                className="min-w-0 flex-1 accent-[var(--accent)]"
                                onChange={(event) => {
                                    setCursor(bars[Number(event.target.value)].start);
                                }}
                            />
                        </label>
                    </div>
                    <p className="mt-1.5 text-[11px] leading-relaxed text-secondary">
                        Showing {bars.length} of {result.bars.length} recorded candles · Single-sample buckets draw flat candles.
                    </p>
                </>
            )}
        </div>
    );
}
