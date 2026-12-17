import { Activity, Bell, CheckCircle2, ShieldCheck, SlidersHorizontal } from 'lucide-react';

/**
 * Schematic, theme-aware product previews for the TradeFlow landing page.
 * All visuals are illustrative only — no real stock prices or fabricated financial returns.
 */

export function HeroWorkspacePreview() {
    const candles = [
        { x: 24, high: 96, low: 134, top: 106, height: 18, up: true },
        { x: 52, high: 88, low: 124, top: 96, height: 18, up: true },
        { x: 80, high: 92, low: 130, top: 102, height: 20, up: false },
        { x: 108, high: 74, low: 112, top: 82, height: 22, up: true },
        { x: 136, high: 78, low: 114, top: 86, height: 16, up: false },
        { x: 164, high: 62, low: 98, top: 68, height: 22, up: true },
        { x: 192, high: 66, low: 102, top: 76, height: 18, up: false },
        { x: 220, high: 48, low: 88, top: 56, height: 22, up: true },
        { x: 248, high: 52, low: 82, top: 60, height: 14, up: true },
        { x: 276, high: 34, low: 70, top: 42, height: 20, up: true },
        { x: 304, high: 40, low: 76, top: 48, height: 18, up: false },
        { x: 332, high: 24, low: 58, top: 30, height: 18, up: true },
    ];

    return (
        <figure className="min-w-0">
            <div className="relative overflow-hidden rounded-xl border border-rule bg-panel shadow-[var(--shadow)]">
                <div className="relative h-28 overflow-hidden border-b border-rule sm:h-32">
                    <img
                        src={`${import.meta.env.BASE_URL}media/studio-city.jpg`}
                        alt="Monochrome financial district skyline"
                        className="h-full w-full object-cover object-center opacity-55 grayscale"
                    />
                    <div
                        className="absolute inset-0 bg-gradient-to-t from-[var(--surface)] via-[var(--surface)]/55 to-transparent"
                        aria-hidden="true"
                    />
                    <div className="absolute inset-x-4 bottom-3 flex flex-wrap items-center justify-between gap-2">
                        <span className="inline-flex items-center gap-2 rounded-md border border-rule bg-canvas/90 px-2.5 py-1 text-xs font-semibold text-ink">
                            <Activity size={14} className="text-action" aria-hidden="true" />
                            TradeFlow Market Lab
                        </span>
                        <span className="rounded border border-rule bg-canvas/90 px-2 py-0.5 font-mono text-[10px] uppercase tracking-wider text-secondary">
                            Illustrative preview
                        </span>
                    </div>
                </div>

                <div className="grid gap-3 p-4 sm:grid-cols-[120px_minmax(0,1fr)] sm:p-5">
                    <div className="hidden flex-col justify-between rounded-lg border border-rule bg-canvas/70 p-2.5 sm:flex">
                        <div>
                            <p className="font-mono text-[9px] uppercase tracking-widest text-secondary">
                                Market watch
                            </p>
                            <div className="mt-2.5 grid gap-1.5">
                                {[
                                    ['Instrument A', true],
                                    ['Instrument B', false],
                                    ['Instrument C', false],
                                    ['Instrument D', false],
                                ].map(([label, active]) => (
                                    <div
                                        key={label}
                                        className={`flex items-center justify-between rounded px-2 py-1.5 text-[10px] ${
                                            active
                                                ? 'border-l-2 border-action bg-raised font-semibold text-ink'
                                                : 'text-secondary'
                                        }`}
                                    >
                                        <span className="truncate">{label}</span>
                                        <span
                                            className={`h-1.5 w-1.5 rounded-full ${
                                                active ? 'bg-action' : 'bg-rule'
                                            }`}
                                            aria-hidden="true"
                                        />
                                    </div>
                                ))}
                            </div>
                        </div>
                        <p className="mt-3 border-t border-rule pt-2 font-mono text-[9px] text-secondary">
                            Simulated feed
                        </p>
                    </div>

                    <div className="min-w-0 rounded-lg border border-rule bg-canvas/70 p-3">
                        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-rule pb-2">
                            <div className="flex items-center gap-1.5">
                                <span className="rounded bg-raised px-1.5 py-0.5 font-mono text-[10px] font-semibold text-action">
                                    Candles
                                </span>
                                <span className="rounded border border-rule px-1.5 py-0.5 font-mono text-[10px] text-secondary">
                                    SMA 20
                                </span>
                                <span className="rounded border border-rule px-1.5 py-0.5 font-mono text-[10px] text-secondary">
                                    EMA 20
                                </span>
                                <span className="rounded border border-rule px-1.5 py-0.5 font-mono text-[10px] text-secondary">
                                    RSI 14
                                </span>
                            </div>
                            <span className="font-mono text-[10px] text-secondary">
                                Simulated bars
                            </span>
                        </div>

                        <div className="mt-2.5">
                            <svg
                                viewBox="0 0 360 154"
                                className="h-36 w-full sm:h-40"
                                role="img"
                                aria-label="Illustrative candlestick chart with moving average overlay"
                            >
                                {[28, 62, 96, 130].map((y) => (
                                    <line
                                        key={y}
                                        x1="8"
                                        y1={y}
                                        x2="352"
                                        y2={y}
                                        stroke="var(--line)"
                                        strokeDasharray="3 5"
                                    />
                                ))}
                                <path
                                    d="M24 116 L52 106 L80 110 L108 93 L136 96 L164 80 L192 84 L220 67 L248 66 L276 52 L304 56 L332 40"
                                    fill="none"
                                    stroke="var(--warm)"
                                    strokeWidth="1.6"
                                    strokeLinejoin="round"
                                />
                                <path
                                    d="M24 126 L52 120 L80 118 L108 109 L136 105 L164 96 L192 94 L220 84 L248 80 L276 70 L304 68 L332 58"
                                    fill="none"
                                    stroke="var(--accent)"
                                    strokeWidth="1.4"
                                    strokeDasharray="4 3"
                                    strokeLinejoin="round"
                                />
                                {candles.map((bar) => {
                                    const fill = bar.up ? 'var(--good)' : 'var(--bad)';
                                    return (
                                        <g key={bar.x}>
                                            <line
                                                x1={bar.x}
                                                y1={bar.high}
                                                x2={bar.x}
                                                y2={bar.low}
                                                stroke={fill}
                                                strokeWidth="1.4"
                                            />
                                            <rect
                                                x={bar.x - 5}
                                                y={bar.top}
                                                width="10"
                                                height={bar.height}
                                                rx="1.5"
                                                fill={fill}
                                            />
                                        </g>
                                    );
                                })}
                            </svg>
                        </div>

                        <div className="mt-2 grid gap-2 border-t border-rule pt-2.5 sm:grid-cols-2">
                            <div className="flex items-center gap-2 text-xs">
                                <CheckCircle2 size={14} className="shrink-0 text-action" aria-hidden="true" />
                                <span className="text-secondary">
                                    Two-step order review before execution
                                </span>
                            </div>
                            <div className="flex items-center justify-between rounded-md border border-rule bg-panel px-2.5 py-1.5 text-xs sm:justify-end sm:gap-3">
                                <span className="text-secondary">Virtual capital</span>
                                <strong className="font-semibold tabular-nums text-ink">
                                    ₹1,00,000
                                </strong>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <figcaption className="mt-3 flex flex-wrap items-center justify-between gap-2 px-1 text-xs text-secondary">
                <span className="inline-flex items-center gap-1.5">
                    <ShieldCheck size={14} className="text-action" aria-hidden="true" />
                    Illustrative workspace schematic · No live quotes or real funds
                </span>
                <span className="font-mono text-[10px] uppercase tracking-wider">
                    Educational simulation
                </span>
            </figcaption>
        </figure>
    );
}

export function TourPreviewVisual({ activeTab }) {
    if (activeTab === 'trading') {
        return (
            <div className="grid gap-3">
                <div className="flex flex-wrap items-center justify-between gap-2 border-b border-rule pb-2.5 text-xs">
                    <div className="flex items-center gap-1.5">
                        <span className="rounded bg-raised px-2 py-0.5 font-mono text-[11px] font-semibold text-action">
                            1D · 15m
                        </span>
                        <span className="rounded border border-rule px-2 py-0.5 font-mono text-[11px] text-secondary">
                            Candles
                        </span>
                        <span className="rounded border border-rule px-2 py-0.5 font-mono text-[11px] text-secondary">
                            SMA 20 · EMA 20 · RSI 14
                        </span>
                    </div>
                    <span className="font-mono text-[10px] uppercase tracking-wider text-secondary">
                        Illustrative preview
                    </span>
                </div>
                <svg
                    viewBox="0 0 420 175"
                    className="h-44 w-full"
                    role="img"
                    aria-label="Illustrative candlestick and RSI momentum chart"
                >
                    {[24, 62, 100].map((y) => (
                        <line key={y} x1="10" y1={y} x2="410" y2={y} stroke="var(--line)" strokeDasharray="3 5" />
                    ))}
                    <path
                        d="M22 92 L58 84 L94 88 L130 70 L166 74 L202 58 L238 62 L274 44 L310 48 L346 34 L388 28"
                        fill="none"
                        stroke="var(--warm)"
                        strokeWidth="1.7"
                    />
                    {[
                        [22, 76, 108, 84, 16, true],
                        [58, 66, 98, 74, 16, true],
                        [94, 72, 104, 80, 14, false],
                        [130, 52, 86, 60, 18, true],
                        [166, 58, 90, 66, 14, false],
                        [202, 42, 76, 48, 20, true],
                        [238, 48, 80, 56, 14, false],
                        [274, 30, 64, 36, 18, true],
                        [310, 36, 68, 44, 14, false],
                        [346, 20, 54, 26, 18, true],
                        [388, 16, 48, 22, 16, true],
                    ].map(([cx, hi, lo, top, h, up]) => (
                        <g key={cx}>
                            <line x1={cx} y1={hi} x2={cx} y2={lo} stroke={up ? 'var(--good)' : 'var(--bad)'} strokeWidth="1.5" />
                            <rect x={cx - 6} y={top} width="12" height={h} rx="1.5" fill={up ? 'var(--good)' : 'var(--bad)'} />
                        </g>
                    ))}
                    <line x1="10" y1="126" x2="410" y2="126" stroke="var(--line)" />
                    <line x1="10" y1="142" x2="410" y2="142" stroke="var(--line)" strokeDasharray="2 4" />
                    <line x1="10" y1="160" x2="410" y2="160" stroke="var(--line)" strokeDasharray="2 4" />
                    <path
                        d="M22 156 L58 150 L94 154 L130 144 L166 148 L202 138 L238 143 L274 135 L310 140 L346 132 L388 134"
                        fill="none"
                        stroke="var(--accent)"
                        strokeWidth="1.6"
                    />
                    <text x="12" y="138" fill="var(--muted)" fontSize="9" fontFamily="ui-monospace, monospace">
                        RSI 14 BAND (30–70)
                    </text>
                </svg>
                <div className="grid grid-cols-2 gap-2 border-t border-rule pt-3 text-xs">
                    <div className="rounded-md border border-rule bg-panel px-3 py-2">
                        <span className="block font-mono text-[10px] uppercase text-secondary">Step 1</span>
                        <strong className="mt-0.5 block font-medium text-ink">Select side &amp; share count</strong>
                    </div>
                    <div className="rounded-md border border-action/40 bg-panel px-3 py-2">
                        <span className="block font-mono text-[10px] uppercase text-action">Step 2</span>
                        <strong className="mt-0.5 block font-medium text-ink">Review &amp; confirm order</strong>
                    </div>
                </div>
            </div>
        );
    }

    if (activeTab === 'portfolio') {
        return (
            <div className="grid gap-4">
                <div className="flex items-center justify-between border-b border-rule pb-2.5 text-xs">
                    <span className="font-semibold text-ink">Allocation &amp; Cost Basis</span>
                    <span className="font-mono text-[10px] uppercase tracking-wider text-secondary">
                        Illustrative preview
                    </span>
                </div>
                <div className="grid items-center gap-4 sm:grid-cols-[150px_minmax(0,1fr)]">
                    <svg
                        viewBox="0 0 140 140"
                        className="mx-auto h-36 w-36"
                        role="img"
                        aria-label="Illustrative capital allocation ring"
                    >
                        <circle cx="70" cy="70" r="50" fill="none" stroke="var(--line)" strokeWidth="14" />
                        <circle
                            cx="70"
                            cy="70"
                            r="50"
                            fill="none"
                            stroke="var(--accent)"
                            strokeWidth="14"
                            strokeDasharray="175 314"
                            transform="rotate(-90 70 70)"
                        />
                        <circle
                            cx="70"
                            cy="70"
                            r="50"
                            fill="none"
                            stroke="var(--warm)"
                            strokeWidth="14"
                            strokeDasharray="78 314"
                            strokeDashoffset="-178"
                            transform="rotate(-90 70 70)"
                        />
                        <text x="70" y="67" textAnchor="middle" fill="var(--text)" fontSize="11" fontWeight="600">
                            Cash &amp;
                        </text>
                        <text x="70" y="82" textAnchor="middle" fill="var(--muted)" fontSize="10">
                            Holdings
                        </text>
                    </svg>
                    <div className="grid gap-2.5">
                        {[
                            ['Weighted avg. cost', 'Recalculated automatically as you add shares'],
                            ['Unrealized P&L', 'Compares current simulated value against cost basis'],
                            ['Available virtual cash', 'Updated immediately after every filled order'],
                        ].map(([label, desc]) => (
                            <div key={label} className="rounded-md border border-rule bg-panel px-3 py-2">
                                <strong className="block text-xs font-semibold text-ink">{label}</strong>
                                <span className="mt-0.5 block text-[11px] text-secondary">{desc}</span>
                            </div>
                        ))}
                    </div>
                </div>
            </div>
        );
    }

    if (activeTab === 'alerts') {
        return (
            <div className="grid gap-3">
                <div className="flex items-center justify-between border-b border-rule pb-2.5 text-xs">
                    <span className="inline-flex items-center gap-1.5 font-semibold text-ink">
                        <Bell size={14} className="text-action" aria-hidden="true" />
                        Target-price Watchlist Monitor
                    </span>
                    <span className="font-mono text-[10px] uppercase tracking-wider text-secondary">
                        Illustrative preview
                    </span>
                </div>
                <svg
                    viewBox="0 0 420 140"
                    className="h-36 w-full"
                    role="img"
                    aria-label="Illustrative price path crossing an upper target alert line"
                >
                    <line x1="12" y1="42" x2="408" y2="42" stroke="var(--accent)" strokeWidth="1.4" strokeDasharray="5 4" />
                    <line x1="12" y1="108" x2="408" y2="108" stroke="var(--bad)" strokeWidth="1.2" strokeDasharray="5 4" />
                    <path
                        d="M16 96 L70 86 L124 92 L178 72 L232 66 L284 42 L338 30 L398 34"
                        fill="none"
                        stroke="var(--text)"
                        strokeWidth="2"
                        strokeLinejoin="round"
                    />
                    <circle cx="284" cy="42" r="5" fill="var(--accent)" />
                    <circle cx="284" cy="42" r="10" fill="none" stroke="var(--accent)" strokeOpacity="0.45" />
                    <text x="16" y="34" fill="var(--accent)" fontSize="10" fontFamily="ui-monospace, monospace">
                        TARGET ABOVE · TRIGGERED
                    </text>
                    <text x="16" y="124" fill="var(--muted)" fontSize="10" fontFamily="ui-monospace, monospace">
                        TARGET BELOW · WATCHING
                    </text>
                </svg>
                <div className="rounded-md border border-action/40 bg-panel px-3 py-2.5 text-xs text-secondary">
                    <strong className="text-ink">In-app notification only:</strong> Alerts highlight in
                    the workspace when simulated quotes cross your chosen threshold — they never auto-place
                    orders or send external SMS/emails.
                </div>
            </div>
        );
    }

    if (activeTab === 'analytics') {
        return (
            <div className="grid gap-3">
                <div className="flex items-center justify-between border-b border-rule pb-2.5 text-xs">
                    <span className="font-semibold text-ink">Recorded Account Equity &amp; Outcomes</span>
                    <span className="font-mono text-[10px] uppercase tracking-wider text-secondary">
                        Illustrative preview
                    </span>
                </div>
                <svg
                    viewBox="0 0 420 142"
                    className="h-36 w-full"
                    role="img"
                    aria-label="Illustrative portfolio equity progression curve"
                >
                    {[24, 62, 100, 128].map((y) => (
                        <line key={y} x1="10" y1={y} x2="410" y2={y} stroke="var(--line)" strokeDasharray="3 5" />
                    ))}
                    <path
                        d="M16 108 L76 100 L136 104 L196 86 L256 76 L316 80 L376 54 L404 46"
                        fill="none"
                        stroke="var(--accent)"
                        strokeWidth="2.2"
                        strokeLinejoin="round"
                    />
                    <path
                        d="M16 108 L76 100 L136 104 L196 86 L256 76 L316 80 L376 54 L404 46 L404 128 L16 128 Z"
                        fill="var(--accent)"
                        fillOpacity="0.1"
                    />
                    {[16, 136, 256, 404].map((cx, i) => {
                        const ys = [108, 104, 76, 46];
                        return <circle key={cx} cx={cx} cy={ys[i]} r="3.5" fill="var(--accent)" />;
                    })}
                </svg>
                <div className="grid grid-cols-3 gap-2 text-xs">
                    {['Portfolio snapshots', 'Sell-trade outcomes', 'CSV report export'].map((item) => (
                        <div key={item} className="rounded-md border border-rule bg-panel px-2.5 py-2 text-center font-medium text-ink">
                            {item}
                        </div>
                    ))}
                </div>
            </div>
        );
    }

    return (
        <div className="grid gap-3">
            <div className="flex items-center justify-between border-b border-rule pb-2.5 text-xs">
                <span className="inline-flex items-center gap-1.5 font-semibold text-ink">
                    <SlidersHorizontal size={14} className="text-action" aria-hidden="true" />
                    Strategy Backtest vs. Buy-and-Hold
                </span>
                <span className="font-mono text-[10px] uppercase tracking-wider text-secondary">
                    Illustrative preview
                </span>
            </div>
            <svg
                viewBox="0 0 420 142"
                className="h-36 w-full"
                role="img"
                aria-label="Illustrative SMA crossover and RSI backtest comparison"
            >
                {[28, 66, 104].map((y) => (
                    <line key={y} x1="10" y1={y} x2="410" y2={y} stroke="var(--line)" strokeDasharray="3 5" />
                ))}
                <path
                    d="M16 104 L80 96 L144 82 L208 92 L272 64 L336 60 L402 44"
                    fill="none"
                    stroke="var(--muted)"
                    strokeWidth="1.6"
                    strokeDasharray="5 4"
                />
                <path
                    d="M16 104 L80 100 L144 74 L208 78 L272 52 L336 46 L402 30"
                    fill="none"
                    stroke="var(--accent)"
                    strokeWidth="2.1"
                />
                <circle cx="116" cy="84" r="4.5" fill="var(--good)" />
                <circle cx="228" cy="72" r="4.5" fill="var(--bad)" />
                <circle cx="290" cy="50" r="4.5" fill="var(--good)" />
                <text x="16" y="128" fill="var(--muted)" fontSize="9.5" fontFamily="ui-monospace, monospace">
                    SOLID: STRATEGY RULE · DASHED: BUY &amp; HOLD BENCHMARK
                </text>
            </svg>
            <div className="rounded-md border border-rule bg-panel px-3 py-2 text-xs text-secondary">
                <strong className="text-ink">Isolated sandbox:</strong> Backtesting evaluates SMA
                crossover and RSI rules on recorded simulated history without touching your paper cash or
                holdings.
            </div>
        </div>
    );
}

export function ConceptMiniDiagram({ type }) {
    if (type === 'paper') {
        return (
            <svg viewBox="0 0 120 44" className="h-9 w-24 shrink-0" aria-hidden="true">
                <rect x="6" y="6" width="108" height="32" rx="5" fill="none" stroke="var(--line)" strokeWidth="1.4" />
                <rect x="14" y="14" width="34" height="6" rx="2" fill="var(--accent)" />
                <rect x="14" y="25" width="54" height="5" rx="2" fill="var(--line)" />
                <circle cx="98" cy="22" r="7" fill="none" stroke="var(--accent)" strokeWidth="1.6" />
                <path d="M95 22 L97.5 24.5 L102 19.5" fill="none" stroke="var(--accent)" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
        );
    }
    if (type === 'candle') {
        return (
            <svg viewBox="0 0 120 44" className="h-9 w-24 shrink-0" aria-hidden="true">
                <line x1="24" y1="5" x2="24" y2="39" stroke="var(--good)" strokeWidth="1.6" />
                <rect x="18" y="13" width="12" height="16" rx="1.5" fill="var(--good)" />
                <line x1="58" y1="8" x2="58" y2="40" stroke="var(--bad)" strokeWidth="1.6" />
                <rect x="52" y="16" width="12" height="14" rx="1.5" fill="var(--bad)" />
                <line x1="92" y1="4" x2="92" y2="36" stroke="var(--good)" strokeWidth="1.6" />
                <rect x="86" y="11" width="12" height="15" rx="1.5" fill="var(--good)" />
            </svg>
        );
    }
    if (type === 'portfolio') {
        return (
            <svg viewBox="0 0 120 44" className="h-9 w-24 shrink-0" aria-hidden="true">
                <rect x="8" y="10" width="66" height="8" rx="3" fill="var(--accent)" />
                <rect x="78" y="10" width="34" height="8" rx="3" fill="var(--warm)" />
                <rect x="8" y="26" width="44" height="6" rx="2" fill="var(--line)" />
                <rect x="56" y="26" width="56" height="6" rx="2" fill="var(--good)" fillOpacity="0.65" />
            </svg>
        );
    }
    if (type === 'alert') {
        return (
            <svg viewBox="0 0 120 44" className="h-9 w-24 shrink-0" aria-hidden="true">
                <line x1="6" y1="15" x2="114" y2="15" stroke="var(--accent)" strokeDasharray="4 3" />
                <path d="M8 36 L38 28 L64 25 L84 15 L112 9" fill="none" stroke="var(--text)" strokeWidth="1.8" />
                <circle cx="84" cy="15" r="4" fill="var(--accent)" />
            </svg>
        );
    }
    if (type === 'conditional') {
        return (
            <svg viewBox="0 0 120 44" className="h-9 w-24 shrink-0" aria-hidden="true">
                <line x1="8" y1="11" x2="112" y2="11" stroke="var(--good)" strokeDasharray="3 3" />
                <line x1="8" y1="33" x2="112" y2="33" stroke="var(--bad)" strokeDasharray="3 3" />
                <path d="M10 24 L44 19 L74 31 L108 13" fill="none" stroke="var(--muted)" strokeWidth="1.6" />
            </svg>
        );
    }
    return (
        <svg viewBox="0 0 120 44" className="h-9 w-24 shrink-0" aria-hidden="true">
            <path d="M8 34 L34 26 L60 30 L86 17 L112 11" fill="none" stroke="var(--accent)" strokeWidth="1.8" />
            <path d="M8 36 L34 32 L60 28 L86 22 L112 18" fill="none" stroke="var(--warm)" strokeWidth="1.4" strokeDasharray="3 3" />
        </svg>
    );
}

export function AnalyticsArcMotif() {
    return (
        <svg
            viewBox="0 0 220 180"
            className="pointer-events-none absolute -bottom-6 -right-6 hidden h-40 w-48 opacity-35 sm:block"
            aria-hidden="true"
        >
            {[34, 52, 70, 88, 106].map((r, idx) => (
                <circle
                    key={r}
                    cx="155"
                    cy="135"
                    r={r}
                    fill="none"
                    stroke={idx % 2 === 0 ? 'var(--accent)' : 'var(--line)'}
                    strokeWidth="1.5"
                    strokeDasharray={idx === 2 ? '6 5' : undefined}
                />
            ))}
        </svg>
    );
}
