import { useState } from 'react';
import {
    Bell,
    ChartCandlestick,
    ChartNoAxesCombined,
    FlaskConical,
    Wallet,
} from 'lucide-react';
import { TourPreviewVisual } from './LandingIllustrations.jsx';

const TOUR_ITEMS = [
    {
        id: 'trading',
        label: 'Trading',
        icon: ChartCandlestick,
        eyebrow: 'Market & Trade',
        headline: 'Read simulated price structure before you act.',
        description:
            'Inspect observed candlestick or line history across timeframes, toggle SMA 20, SMA 50, EMA 20, and RSI 14, and submit paper buy or sell orders through a two-step review flow.',
        highlights: [
            'Searchable Market Watch synced with chart and order ticket',
            'Observed OHLC buckets — missing periods stay blank, never fabricated',
            'Server-side execution pricing with duplicate-submission protection',
        ],
    },
    {
        id: 'portfolio',
        label: 'Portfolio management',
        icon: Wallet,
        eyebrow: 'Holdings & Allocation',
        headline: 'Track every position against your weighted cost basis.',
        description:
            'See how virtual cash and open holdings divide your account. TradeFlow recalculates weighted average purchase price automatically as you add or trim shares.',
        highlights: [
            'Clear view of available virtual cash, holdings value, and net worth',
            'Separate unrealized and realized profit/loss reporting',
            'Direct jump from any holding straight into the trading workspace',
        ],
    },
    {
        id: 'alerts',
        label: 'Price alerts',
        icon: Bell,
        eyebrow: 'Watchlist & Alerts',
        headline: 'Follow favourite stocks without watching the screen all day.',
        description:
            'Save instruments to a personal watchlist and set above-or-below simulated price targets. When the simulator crosses a target, an in-app alert records the event.',
        highlights: [
            'Custom above-target and below-target price rules',
            'Unread alert counter in workspace navigation',
            'Informational notifications only — never executes orders automatically',
        ],
    },
    {
        id: 'analytics',
        label: 'Performance analytics',
        icon: ChartNoAxesCombined,
        eyebrow: 'Account Review',
        headline: 'Turn completed trades into measurable feedback.',
        description:
            'Review recorded portfolio snapshots over time, inspect sell-trade outcomes, and export clean CSV reports to examine your habits outside the browser.',
        highlights: [
            'Recorded equity progression built from real account snapshots',
            'Summary of closed trade outcomes and net returns',
            'One-click CSV export for personal study and record-keeping',
        ],
    },
    {
        id: 'research',
        label: 'Strategy research',
        icon: FlaskConical,
        eyebrow: 'Strategy Lab',
        headline: 'Test rule-based ideas without risking your paper balance.',
        description:
            'Study historical risk metrics and simulate SMA crossover or RSI strategies against recorded simulated price history, comparing outcomes side-by-side with buy and hold.',
        highlights: [
            'Fixed SMA 5 / 20 crossover and RSI 14 rule presets',
            'Benchmark comparison against buy-and-hold on the same window',
            'Completely isolated from your paper cash and holdings',
        ],
    },
];

export default function ProductTour() {
    const [activeId, setActiveId] = useState(TOUR_ITEMS[0].id);
    const active = TOUR_ITEMS.find((item) => item.id === activeId) ?? TOUR_ITEMS[0];

    function handleKeyDown(event, index) {
        let nextIndex = null;
        if (event.key === 'ArrowRight') {
            nextIndex = (index + 1) % TOUR_ITEMS.length;
        } else if (event.key === 'ArrowLeft') {
            nextIndex = (index - 1 + TOUR_ITEMS.length) % TOUR_ITEMS.length;
        } else if (event.key === 'Home') {
            nextIndex = 0;
        } else if (event.key === 'End') {
            nextIndex = TOUR_ITEMS.length - 1;
        } else {
            return;
        }
        event.preventDefault();
        const next = TOUR_ITEMS[nextIndex];
        setActiveId(next.id);
        document.getElementById(`tour-tab-${next.id}`)?.focus();
    }

    return (
        <div className="mt-10 overflow-hidden rounded-xl border border-rule bg-panel">
            <div
                role="tablist"
                aria-label="Interactive workspace preview tour"
                className="flex flex-wrap gap-1.5 border-b border-rule bg-canvas/50 p-2.5 sm:p-3"
            >
                {TOUR_ITEMS.map((item, index) => {
                    const Icon = item.icon;
                    const selected = item.id === active.id;
                    return (
                        <button
                            key={item.id}
                            id={`tour-tab-${item.id}`}
                            type="button"
                            role="tab"
                            aria-selected={selected}
                            aria-controls={`tour-panel-${item.id}`}
                            tabIndex={selected ? 0 : -1}
                            onClick={() => setActiveId(item.id)}
                            onKeyDown={(event) => handleKeyDown(event, index)}
                            className={`inline-flex min-h-10 items-center gap-2 rounded-md px-3.5 py-2 text-xs font-semibold transition-colors sm:text-sm ${
                                selected
                                    ? 'bg-action text-action-ink'
                                    : 'border border-transparent text-secondary hover:border-rule hover:bg-raised hover:text-ink'
                            }`}
                        >
                            <Icon size={16} aria-hidden="true" />
                            <span>{item.label}</span>
                        </button>
                    );
                })}
            </div>

            <div
                id={`tour-panel-${active.id}`}
                role="tabpanel"
                aria-labelledby={`tour-tab-${active.id}`}
                className="grid items-center gap-8 p-5 sm:p-7 lg:grid-cols-[1fr_1.2fr] lg:p-8"
            >
                <div className="min-w-0">
                    <p className="font-mono text-[11px] font-medium uppercase tracking-[0.16em] text-action">
                        {active.eyebrow}
                    </p>
                    <h3 className="mt-3 text-xl font-semibold leading-snug tracking-tight text-ink sm:text-2xl">
                        {active.headline}
                    </h3>
                    <p className="mt-3 text-sm leading-relaxed text-secondary">
                        {active.description}
                    </p>
                    <ul className="mt-5 grid gap-2.5 border-t border-rule pt-4 text-sm text-ink">
                        {active.highlights.map((point) => (
                            <li key={point} className="flex items-start gap-2.5">
                                <span
                                    className="mt-2 h-1.5 w-1.5 shrink-0 rounded-full bg-action"
                                    aria-hidden="true"
                                />
                                <span className="text-xs leading-relaxed text-secondary sm:text-sm">
                                    {point}
                                </span>
                            </li>
                        ))}
                    </ul>
                </div>

                <div className="min-w-0 rounded-lg border border-rule bg-canvas p-4 sm:p-5">
                    <TourPreviewVisual activeTab={active.id} />
                </div>
            </div>
        </div>
    );
}
