import {
    ArrowDownRight,
    ArrowUpRight,
    Banknote,
    Bell,
    Briefcase,
    ChartCandlestick,
    ChartNoAxesCombined,
    CheckCircle2,
    Clock,
    Compass,
    FlaskConical,
    ListOrdered,
    ShieldCheck,
    TrendingUp,
    Wallet,
} from 'lucide-react';
import Holdings from './Holdings.jsx';
import MarketTable from './MarketTable.jsx';
import { dateTime, inr, signedMoney, tone } from '../utils/format.js';

const ALLOCATION_COLORS = [
    '#5b9cf6',
    '#e0b467',
    '#b58af0',
    '#eb7f74',
    '#3cc4b6',
    '#94b86b',
];

function EmptyPositionsCard({ onExplore }) {
    return (
        <div className="flex flex-col items-center justify-center px-5 py-9 text-center sm:px-8">
            <svg
                viewBox="0 0 140 64"
                className="mb-4 h-14 w-32 opacity-90"
                aria-hidden="true"
            >
                <rect
                    x="10"
                    y="10"
                    width="120"
                    height="44"
                    rx="8"
                    fill="none"
                    stroke="var(--line)"
                    strokeWidth="1.4"
                    strokeDasharray="4 4"
                />
                <rect x="22" y="24" width="38" height="7" rx="3" fill="var(--accent)" fillOpacity="0.8" />
                <rect x="22" y="37" width="62" height="5" rx="2.5" fill="var(--line)" />
                <circle cx="106" cy="32" r="10" fill="none" stroke="var(--accent)" strokeWidth="1.6" />
                <path
                    d="M102 32 h8 M106 28 v8"
                    stroke="var(--accent)"
                    strokeWidth="1.6"
                    strokeLinecap="round"
                />
            </svg>
            <h3 className="text-base font-semibold tracking-tight text-ink">
                No open positions yet
            </h3>
            <p className="mt-1.5 max-w-md text-xs leading-relaxed text-secondary sm:text-sm">
                Once you place your first simulated buy order, your shares, weighted average cost,
                market value, and unrealized P&amp;L will appear here automatically.
            </p>
            <button
                type="button"
                onClick={onExplore}
                className="mt-5 inline-flex min-h-10 items-center justify-center gap-2 rounded-lg bg-action px-4 py-2 text-xs font-semibold text-action-ink transition-opacity hover:opacity-90 sm:text-sm"
            >
                Explore stocks to buy
                <ArrowUpRight size={16} aria-hidden="true" />
            </button>
        </div>
    );
}

function AllocationWidget({ portfolio }) {
    const cash = Math.max(0, Number(portfolio.cashBalance) || 0);
    const segments = [
        { name: 'Virtual cash', value: cash, color: 'var(--accent)', isCash: true },
        ...portfolio.holdings.map((holding, idx) => ({
            name: holding.symbol,
            value: Math.max(0, Number(holding.marketValue) || 0),
            color: ALLOCATION_COLORS[idx % ALLOCATION_COLORS.length],
            isCash: false,
        })),
    ];
    const total = segments.reduce((sum, item) => sum + item.value, 0);
    const cashPercent = total > 0 ? ((cash / total) * 100).toFixed(1) : '100.0';

    return (
        <section className="panel min-w-0 overflow-hidden rounded-xl border border-rule bg-panel">
            <div className="flex items-center justify-between gap-2 border-b border-rule px-5 py-4">
                <div>
                    <h2 className="text-sm font-semibold tracking-tight text-ink">
                        Account allocation
                    </h2>
                    <p className="mt-0.5 text-xs text-secondary">
                        Cash reserve vs. invested holdings
                    </p>
                </div>
                <span className="rounded-md border border-rule bg-raised px-2 py-0.5 font-mono text-[11px] font-medium tabular-nums text-action">
                    {cashPercent}% cash
                </span>
            </div>

            <div className="px-5 py-4">
                <div className="flex items-baseline justify-between gap-2">
                    <span className="text-xs text-secondary">Total account value</span>
                    <strong className="text-lg font-semibold tracking-tight tabular-nums text-ink">
                        {inr(portfolio.netWorth)}
                    </strong>
                </div>

                <div
                    className="my-4 flex h-3 overflow-hidden rounded-full bg-raised"
                    role="img"
                    aria-label={segments.map((s) => `${s.name} ${total > 0 ? ((s.value / total) * 100).toFixed(1) : '0.0'}%`).join(', ')}
                >
                    {total > 0 &&
                        segments
                            .filter((seg) => seg.value > 0)
                            .map((seg) => (
                                <span
                                    key={seg.name}
                                    style={{
                                        width: `${(seg.value / total) * 100}%`,
                                        background: seg.color,
                                    }}
                                    title={`${seg.name}: ${inr(seg.value)}`}
                                />
                            ))}
                </div>

                <div className="grid gap-2.5">
                    {segments.map((seg) => {
                        const pctVal = total > 0 ? ((seg.value / total) * 100).toFixed(1) : '0.0';
                        return (
                            <div
                                key={seg.name}
                                className="flex items-center justify-between gap-2 text-xs"
                            >
                                <span className="flex min-w-0 items-center gap-2 text-secondary">
                                    <span
                                        className="h-2.5 w-2.5 shrink-0 rounded-full"
                                        style={{ background: seg.color }}
                                        aria-hidden="true"
                                    />
                                    <span className="truncate font-medium text-ink">
                                        {seg.name}
                                    </span>
                                </span>
                                <span className="flex shrink-0 items-center gap-3 tabular-nums">
                                    <span className="text-secondary">{inr(seg.value)}</span>
                                    <strong className="w-11 text-right font-semibold text-ink">
                                        {pctVal}%
                                    </strong>
                                </span>
                            </div>
                        );
                    })}
                </div>
            </div>

            <div className="flex items-center justify-between border-t border-rule bg-canvas/45 px-5 py-3 text-xs">
                <span className="text-secondary">Open unrealized P&amp;L</span>
                <strong className={`font-semibold tabular-nums ${tone(portfolio.unrealizedPnl)}`}>
                    {signedMoney(portfolio.unrealizedPnl)}
                </strong>
            </div>
        </section>
    );
}

function ActivityOrProgressCard({ history, portfolio, watchlistCount, onNavigate }) {
    const recentTrades = history?.items?.slice(0, 4) ?? [];
    const hasTrades = recentTrades.length > 0;

    return (
        <section className="panel min-w-0 overflow-hidden rounded-xl border border-rule bg-panel">
            <div className="flex items-center justify-between gap-2 border-b border-rule px-5 py-4">
                <div className="flex items-center gap-2">
                    <Clock size={15} className="text-action" aria-hidden="true" />
                    <h2 className="text-sm font-semibold tracking-tight text-ink">
                        {hasTrades ? 'Recent simulated activity' : 'Learning checklist'}
                    </h2>
                </div>
                {hasTrades && (
                    <button
                        type="button"
                        onClick={() => onNavigate('orders')}
                        className="inline-flex items-center gap-1 text-xs font-medium text-action hover:underline"
                    >
                        All orders <ArrowUpRight size={13} aria-hidden="true" />
                    </button>
                )}
            </div>

            {hasTrades ? (
                <div className="divide-y divide-rule">
                    {recentTrades.map((trade) => {
                        const isBuy = trade.side === 'BUY';
                        return (
                            <div
                                key={trade.id}
                                className="flex items-center justify-between gap-3 px-5 py-3 text-xs"
                            >
                                <div className="flex min-w-0 items-center gap-2.5">
                                    <span
                                        className={`inline-flex shrink-0 items-center rounded px-1.5 py-0.5 font-mono text-[10px] font-semibold uppercase ${
                                            isBuy
                                                ? 'bg-action/15 text-action'
                                                : 'bg-[var(--bad)]/15 text-[var(--bad)]'
                                        }`}
                                    >
                                        {trade.side}
                                    </span>
                                    <div className="min-w-0">
                                        <strong className="block truncate font-semibold text-ink">
                                            {trade.quantity} {trade.symbol}
                                        </strong>
                                        <span className="block truncate text-[11px] text-secondary">
                                            {dateTime(trade.executedAt)}
                                        </span>
                                    </div>
                                </div>
                                <div className="shrink-0 text-right tabular-nums">
                                    <strong className="block font-semibold text-ink">
                                        {inr(trade.totalAmount)}
                                    </strong>
                                    <span className="block text-[11px] text-secondary">
                                        @ {inr(trade.unitPrice)}
                                    </span>
                                </div>
                            </div>
                        );
                    })}
                </div>
            ) : (
                <div className="grid gap-2.5 px-5 py-4 text-xs">
                    {[
                        {
                            done: true,
                            label: 'Paper account funded with virtual INR',
                            meta: inr(portfolio.cashBalance),
                        },
                        {
                            done: watchlistCount > 0,
                            label: 'Save a favourite stock to Watchlist',
                            meta: watchlistCount > 0 ? `${watchlistCount} saved` : 'Optional',
                            action: () => onNavigate('watchlist'),
                        },
                        {
                            done: portfolio.holdings.length > 0,
                            label: 'Place your first simulated trade',
                            meta: 'Next step',
                            action: () => onNavigate('market'),
                        },
                    ].map((step) => (
                        <div
                            key={step.label}
                            className="flex items-center justify-between gap-2 rounded-lg border border-rule bg-canvas/60 px-3 py-2.5"
                        >
                            <span className="flex min-w-0 items-center gap-2">
                                <CheckCircle2
                                    size={14}
                                    className={step.done ? 'shrink-0 text-action' : 'shrink-0 text-secondary/50'}
                                    aria-hidden="true"
                                />
                                <span className="font-medium text-ink">
                                    {step.label}
                                </span>
                            </span>
                            {step.action && !step.done ? (
                                <button
                                    type="button"
                                    onClick={step.action}
                                    className="shrink-0 font-medium text-action hover:underline"
                                >
                                    Open
                                </button>
                            ) : (
                                <span className="shrink-0 font-mono text-[10px] text-secondary">
                                    {step.meta}
                                </span>
                            )}
                        </div>
                    ))}
                </div>
            )}
        </section>
    );
}

export default function PersonalOverview({
    traderName,
    portfolio,
    stocks,
    history,
    symbol,
    unreadAlerts,
    watchlistCount,
    onNavigate,
    onSelect,
}) {
    const firstName = traderName?.trim().split(/\s+/)[0] || 'Trader';
    const hasHoldings = portfolio.holdings.length > 0;
    const netWorthNum = Number(portfolio.netWorth) || 0;
    const cashNum = Number(portfolio.cashBalance) || 0;
    const cashShare = netWorthNum > 0 ? ((cashNum / netWorthNum) * 100).toFixed(1) : '100.0';
    const totalPnlNum = Number(portfolio.totalPnl) || 0;

    const kpis = [
        {
            label: 'Net worth',
            sublabel: 'INR',
            value: inr(portfolio.netWorth),
            meta: `${signedMoney(portfolio.totalPnl)} total P&L`,
            metaTone: tone(portfolio.totalPnl),
            icon: Wallet,
            featured: true,
            trend: totalPnlNum,
        },
        {
            label: 'Available cash',
            sublabel: `${cashShare}% liquid`,
            value: inr(portfolio.cashBalance),
            meta: 'Virtual buying power',
            metaTone: 'text-secondary',
            icon: Banknote,
        },
        {
            label: 'Holdings value',
            sublabel: `${portfolio.holdings.length} open`,
            value: inr(portfolio.holdingsValue),
            meta: hasHoldings
                ? `${signedMoney(portfolio.unrealizedPnl)} unrealized`
                : 'No open positions yet',
            metaTone: hasHoldings ? tone(portfolio.unrealizedPnl) : 'text-secondary',
            icon: Briefcase,
        },
        {
            label: 'Realized P&L',
            sublabel: 'Closed',
            value: signedMoney(portfolio.realizedPnl),
            valueTone: tone(portfolio.realizedPnl),
            meta: `${history?.totalElements ?? 0} executed orders`,
            metaTone: 'text-secondary',
            icon: TrendingUp,
        },
    ];

    const quickTools = [
        {
            key: 'orders',
            title: 'Order history',
            description: 'Review executed orders and fill prices',
            icon: ListOrdered,
        },
        {
            key: 'watchlist',
            title: 'Watchlist & alerts',
            description: 'Track stocks and target-price triggers',
            icon: Bell,
            badge: unreadAlerts > 0 ? `${unreadAlerts} unread` : null,
        },
        {
            key: 'analytics',
            title: 'Performance',
            description: 'Study equity growth and export CSV',
            icon: ChartNoAxesCombined,
        },
        {
            key: 'research',
            title: 'Strategy lab',
            description: 'Backtest SMA & RSI rules safely',
            icon: FlaskConical,
        },
    ];

    return (
        <div className="grid min-w-0 gap-5">
            {/* 1. Welcome Hero Header */}
            <section className="relative overflow-hidden rounded-xl border border-rule border-t-2 border-t-action/80 bg-panel p-5 sm:p-6 lg:p-7">
                <svg
                    viewBox="0 0 260 180"
                    className="pointer-events-none absolute -right-10 -top-10 hidden h-48 w-64 opacity-20 md:block"
                    aria-hidden="true"
                >
                    {[44, 72, 100, 128].map((r, idx) => (
                        <circle
                            key={r}
                            cx="180"
                            cy="70"
                            r={r}
                            fill="none"
                            stroke={idx % 2 === 0 ? 'var(--accent)' : 'var(--line)'}
                            strokeWidth="1.25"
                            strokeDasharray={idx === 2 ? '5 5' : undefined}
                        />
                    ))}
                </svg>

                <div className="relative z-10 flex flex-col gap-5 lg:flex-row lg:items-center lg:justify-between">
                    <div className="min-w-0">
                        <h1 className="text-2xl font-semibold tracking-tight text-ink sm:text-3xl">
                            Welcome back, {firstName}.
                        </h1>
                        <p className="mt-1.5 max-w-2xl text-sm leading-relaxed text-secondary">
                            {hasHoldings
                                ? 'Review your open virtual positions, monitor simulated market updates, or test strategy ideas without financial risk.'
                                : 'Your educational paper-trading workspace is ready. Explore simulated stocks, inspect charts, and practice your first order with virtual INR.'}
                        </p>
                    </div>

                    <div className="flex shrink-0 flex-wrap items-center gap-2.5">
                        <button
                            type="button"
                            onClick={() => onNavigate('market')}
                            className="inline-flex min-h-10 items-center justify-center gap-2 rounded-lg bg-action px-4 py-2.5 text-sm font-semibold text-action-ink transition-opacity hover:opacity-90"
                        >
                            Start trading
                            <ArrowUpRight size={16} aria-hidden="true" />
                        </button>
                        <button
                            type="button"
                            onClick={() => onNavigate(hasHoldings ? 'portfolio' : 'research')}
                            className="inline-flex min-h-10 items-center justify-center gap-2 rounded-lg border border-rule bg-canvas px-4 py-2.5 text-sm font-medium text-ink transition-colors hover:bg-raised"
                        >
                            {hasHoldings ? 'View portfolio' : 'Strategy lab'}
                        </button>
                    </div>
                </div>
            </section>

            {/* 2. KPI Summary Cards */}
            <section aria-label="Account summary" className="grid grid-cols-1 gap-3.5 sm:grid-cols-2 xl:grid-cols-4">
                {kpis.map((kpi) => {
                    const Icon = kpi.icon;
                    return (
                        <article
                            key={kpi.label}
                            className={`flex min-w-0 flex-col justify-between rounded-xl border p-4 transition-colors sm:p-5 ${
                                kpi.featured
                                    ? 'border-action/35 bg-raised/70 hover:border-action/60'
                                    : 'border-rule bg-panel hover:border-secondary/45'
                            }`}
                        >
                            <div className="flex items-center justify-between gap-2">
                                <span className="text-xs font-medium text-secondary">
                                    {kpi.label}
                                </span>
                                <span className="grid h-8 w-8 shrink-0 place-items-center rounded-lg border border-rule bg-canvas/80 text-action">
                                    <Icon size={15} aria-hidden="true" />
                                </span>
                            </div>

                            <div className="mt-3">
                                <strong
                                    className={`block break-words text-xl font-semibold tracking-tight tabular-nums sm:text-2xl ${
                                        kpi.valueTone || 'text-ink'
                                    }`}
                                >
                                    {kpi.value}
                                </strong>
                                <div className="mt-1.5 flex items-center justify-between gap-2 text-xs">
                                    <span className={`inline-flex items-center gap-1 font-medium tabular-nums ${kpi.metaTone}`}>
                                        {kpi.trend > 0 && <ArrowUpRight size={13} aria-hidden="true" />}
                                        {kpi.trend < 0 && <ArrowDownRight size={13} aria-hidden="true" />}
                                        {kpi.meta}
                                    </span>
                                    <span className="font-mono text-[10px] uppercase tracking-wider text-secondary">
                                        {kpi.sublabel}
                                    </span>
                                </div>
                            </div>
                        </article>
                    );
                })}
            </section>

            {/* 3. Guided First-Trade Onboarding (shown when user has no open positions yet) */}
            {!hasHoldings && (
                <section
                    aria-labelledby="onboarding-heading"
                    className="rounded-xl border border-rule bg-panel p-5"
                >
                    <div className="flex flex-wrap items-center justify-between gap-2 border-b border-rule pb-3.5">
                        <div className="flex items-center gap-2">
                            <Compass size={16} className="text-action" aria-hidden="true" />
                            <h2 id="onboarding-heading" className="text-sm font-semibold text-ink">
                                Getting started with paper trading
                            </h2>
                        </div>
                        <span className="inline-flex items-center gap-1.5 text-[11px] text-secondary">
                            <ShieldCheck size={13} className="text-action" aria-hidden="true" />
                            Simulated quotes · Zero real-money risk
                        </span>
                    </div>

                    <div className="mt-4 grid gap-3 md:grid-cols-3">
                        {[
                            {
                                step: '01',
                                title: 'Explore the market',
                                copy: 'Compare simulated INR quotes and search supported instruments.',
                                cta: 'Open Market & trade',
                                onClick: () => onNavigate('market'),
                            },
                            {
                                step: '02',
                                title: 'Review candlestick charts',
                                copy: 'Inspect observed price history alongside SMA, EMA, and RSI 14.',
                                cta: stocks[0] ? `Inspect ${stocks[0].symbol}` : 'Inspect charts',
                                onClick: () =>
                                    stocks[0] ? onSelect(stocks[0].symbol) : onNavigate('market'),
                            },
                            {
                                step: '03',
                                title: 'Place your first paper trade',
                                copy: 'Use your virtual ₹1,00,000 in a guided two-step order review.',
                                cta: 'Start a paper order',
                                onClick: () => onNavigate('market'),
                            },
                        ].map((item) => (
                            <div
                                key={item.step}
                                className="flex flex-col justify-between rounded-lg border border-rule bg-canvas/65 p-4"
                            >
                                <div>
                                    <span className="font-mono text-[11px] font-semibold text-action">
                                        STEP {item.step}
                                    </span>
                                    <h3 className="mt-1.5 text-sm font-semibold text-ink">
                                        {item.title}
                                    </h3>
                                    <p className="mt-1 text-xs leading-relaxed text-secondary">
                                        {item.copy}
                                    </p>
                                </div>
                                <button
                                    type="button"
                                    onClick={item.onClick}
                                    className="mt-3.5 inline-flex items-center gap-1 text-xs font-semibold text-action hover:underline"
                                >
                                    {item.cta} <ArrowUpRight size={13} aria-hidden="true" />
                                </button>
                            </div>
                        ))}
                    </div>
                </section>
            )}

            {/* 4. Main Asymmetric Dashboard Grid */}
            <div className="grid min-w-0 grid-cols-1 items-start gap-5 xl:grid-cols-[minmax(0,1.62fr)_minmax(310px,1fr)]">
                {/* Left: Positions + Market Watch */}
                <div className="grid min-w-0 gap-5">
                    <section className="panel min-w-0 overflow-hidden rounded-xl border border-rule bg-panel">
                        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-rule px-5 py-4">
                            <div>
                                <h2 className="text-sm font-semibold tracking-tight text-ink">
                                    Your positions
                                </h2>
                                <p className="mt-0.5 text-xs text-secondary">
                                    Open simulated holdings and unrealized results
                                </p>
                            </div>
                            <button
                                type="button"
                                onClick={() => onNavigate('portfolio')}
                                className="inline-flex items-center gap-1 text-xs font-semibold text-action hover:underline"
                            >
                                View portfolio <ArrowUpRight size={14} aria-hidden="true" />
                            </button>
                        </div>
                        {hasHoldings ? (
                            <Holdings holdings={portfolio.holdings} onSelect={onSelect} />
                        ) : (
                            <EmptyPositionsCard onExplore={() => onNavigate('market')} />
                        )}
                    </section>

                    <section className="panel min-w-0 overflow-hidden rounded-xl border border-rule bg-panel">
                        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-rule px-5 py-4">
                            <div className="flex items-center gap-2.5">
                                <ChartCandlestick size={16} className="text-action" aria-hidden="true" />
                                <div>
                                    <h2 className="text-sm font-semibold tracking-tight text-ink">
                                        Market watch
                                    </h2>
                                    <p className="mt-0.5 text-xs text-secondary">
                                        Simulated INR quotes · Select any stock to chart &amp; trade
                                    </p>
                                </div>
                            </div>
                            <span className="rounded-md border border-rule bg-raised px-2 py-0.5 font-mono text-[11px] tabular-nums text-secondary">
                                {stocks.length} instruments
                            </span>
                        </div>
                        <div className="min-w-0 pt-3.5">
                            <MarketTable stocks={stocks} selected={symbol} onSelect={onSelect} />
                        </div>
                    </section>
                </div>

                {/* Right: Allocation + Recent Activity/Checklist + Quick Navigation */}
                <div className="grid min-w-0 gap-5">
                    <AllocationWidget portfolio={portfolio} />

                    <ActivityOrProgressCard
                        history={history}
                        portfolio={portfolio}
                        watchlistCount={watchlistCount}
                        onNavigate={onNavigate}
                    />

                    <section aria-label="Workspace shortcuts" className="grid gap-2.5 sm:grid-cols-2 xl:grid-cols-1">
                        {quickTools.map((tool) => {
                            const Icon = tool.icon;
                            return (
                                <button
                                    key={tool.key}
                                    type="button"
                                    onClick={() => onNavigate(tool.key)}
                                    className="group flex min-w-0 items-center gap-3.5 rounded-xl border border-rule bg-panel p-4 text-left transition-colors hover:border-action/45 hover:bg-raised"
                                >
                                    <span className="grid h-10 w-10 shrink-0 place-items-center rounded-lg border border-rule bg-canvas text-action transition-colors group-hover:border-action/40">
                                        <Icon size={18} aria-hidden="true" />
                                    </span>
                                    <span className="min-w-0 flex-1">
                                        <span className="flex items-center gap-2">
                                            <strong className="truncate text-sm font-semibold text-ink">
                                                {tool.title}
                                            </strong>
                                            {tool.badge && (
                                                <span className="rounded bg-action/15 px-1.5 py-0.5 font-mono text-[10px] font-semibold text-action">
                                                    {tool.badge}
                                                </span>
                                            )}
                                        </span>
                                        <span className="mt-0.5 block truncate text-xs text-secondary">
                                            {tool.description}
                                        </span>
                                    </span>
                                    <ArrowUpRight
                                        size={16}
                                        className="shrink-0 text-secondary transition-transform group-hover:translate-x-0.5 group-hover:-translate-y-0.5 group-hover:text-action"
                                        aria-hidden="true"
                                    />
                                </button>
                            );
                        })}
                    </section>
                </div>
            </div>
        </div>
    );
}
