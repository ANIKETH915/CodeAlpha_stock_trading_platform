import { useState } from 'react';
import {
    ArrowDownRight,
    ArrowUpRight,
    Banknote,
    Briefcase,
    PieChart,
    TrendingUp,
    Wallet,
} from 'lucide-react';
import ScrollableTable from './ScrollableTable.jsx';
import { inr, signedMoney, tone } from '../utils/format.js';

const HOLDING_PALETTE = [
    '#5b9cf6',
    '#e0b467',
    '#b58af0',
    '#eb7f74',
    '#3cc4b6',
    '#94b86b',
];

function AllocationDonut({ portfolio }) {
    const [hovered, setHovered] = useState(null);
    const cash = Math.max(0, Number(portfolio.cashBalance) || 0);
    const holdings = portfolio.holdings ?? [];

    const segments = [
        {
            key: 'CASH',
            label: 'Available cash',
            value: cash,
            color: 'var(--accent)',
        },
        ...holdings.map((holding, idx) => ({
            key: holding.symbol,
            label: holding.symbol,
            sublabel: holding.companyName,
            value: Math.max(0, Number(holding.marketValue) || 0),
            color: HOLDING_PALETTE[idx % HOLDING_PALETTE.length],
        })),
    ];

    const total = segments.reduce((sum, item) => sum + item.value, 0);
    const visibleSegments = segments.filter((seg) => seg.value > 0);
    const cashPct = total > 0 ? ((cash / total) * 100).toFixed(1) : '100.0';
    const investedPct = total > 0 ? Math.max(0, 100 - (cash / total) * 100).toFixed(1) : '0.0';

    const radius = 72;
    const circumference = 2 * Math.PI * radius;
    let cumulative = 0;

    const arcs = visibleSegments.map((seg) => {
        const fraction = total > 0 ? seg.value / total : 0;
        const length = fraction * circumference;
        const gap = visibleSegments.length > 1 ? Math.min(3, length * 0.25) : 0;
        const dashLength = Math.max(0, length - gap);
        const offset = -cumulative;
        cumulative += length;
        return {
            ...seg,
            percent: (fraction * 100).toFixed(1),
            dashArray: `${dashLength} ${circumference}`,
            dashOffset: offset,
        };
    });

    const activeSegment = hovered
        ? arcs.find((seg) => seg.key === hovered)
        : null;

    const summaryAria = visibleSegments.length
        ? visibleSegments
              .map(
                  (seg) =>
                      `${seg.label} ${total > 0 ? ((seg.value / total) * 100).toFixed(1) : '0.0'} percent`
              )
              .join(', ')
        : 'Available cash 100 percent';

    return (
        <section className="panel flex min-w-0 flex-col overflow-hidden rounded-xl border border-rule bg-panel">
            <div className="flex flex-wrap items-center justify-between gap-2 border-b border-rule px-5 py-3.5">
                <div className="flex items-center gap-2">
                    <PieChart size={15} className="text-action" aria-hidden="true" />
                    <h2 className="text-sm font-semibold tracking-tight text-ink">
                        Account allocation
                    </h2>
                </div>
                <span className="rounded border border-rule bg-raised px-2 py-0.5 font-mono text-[11px] font-medium tabular-nums text-secondary">
                    {holdings.length ? `${investedPct}% invested` : `${cashPct}% cash`}
                </span>
            </div>

            <div className="flex flex-1 flex-col justify-between px-5 py-5">
                <div className="relative mx-auto flex h-48 w-48 items-center justify-center">
                    <svg
                        viewBox="0 0 180 180"
                        className="h-full w-full -rotate-90"
                        role="img"
                        aria-label={`Account allocation donut chart: ${summaryAria}`}
                    >
                        <circle
                            cx="90"
                            cy="90"
                            r={radius}
                            fill="none"
                            stroke="var(--surface-2)"
                            strokeWidth="17"
                        />
                        <circle
                            cx="90"
                            cy="90"
                            r={57}
                            fill="none"
                            stroke="var(--line)"
                            strokeWidth="1"
                            opacity="0.45"
                        />
                        {arcs.map((arc) => {
                            const isHighlighted = !hovered || hovered === arc.key;
                            return (
                                <circle
                                    key={arc.key}
                                    cx="90"
                                    cy="90"
                                    r={radius}
                                    fill="none"
                                    stroke={arc.color}
                                    strokeWidth={hovered === arc.key ? '19' : '17'}
                                    strokeDasharray={arc.dashArray}
                                    strokeDashoffset={arc.dashOffset}
                                    opacity={isHighlighted ? 1 : 0.32}
                                    className="cursor-pointer transition-opacity"
                                    onMouseEnter={() => setHovered(arc.key)}
                                    onMouseLeave={() => setHovered(null)}
                                >
                                    <title>
                                        {arc.label}: {inr(arc.value)} ({arc.percent}%)
                                    </title>
                                </circle>
                            );
                        })}
                    </svg>

                    <div className="pointer-events-none absolute inset-0 flex flex-col items-center justify-center px-6 text-center">
                        <span className="max-w-full truncate text-[10px] font-medium uppercase tracking-wider text-secondary">
                            {activeSegment ? activeSegment.label : 'Account value'}
                        </span>
                        <strong className="mt-0.5 text-sm font-semibold tracking-tight tabular-nums text-ink">
                            {activeSegment ? inr(activeSegment.value) : inr(portfolio.netWorth)}
                        </strong>
                        {activeSegment && (
                            <span className="mt-0.5 font-mono text-[11px] font-semibold tabular-nums text-action">
                                {activeSegment.percent}%
                            </span>
                        )}
                    </div>
                </div>

                <div className="mt-5 grid gap-1.5">
                    {segments.map((seg) => {
                        const pctVal = total > 0 ? ((seg.value / total) * 100).toFixed(1) : '0.0';
                        const isActive = hovered === seg.key;
                        return (
                            <button
                                key={seg.key}
                                type="button"
                                onMouseEnter={() => setHovered(seg.key)}
                                onMouseLeave={() => setHovered(null)}
                                onFocus={() => setHovered(seg.key)}
                                onBlur={() => setHovered(null)}
                                className={`flex w-full items-center justify-between gap-2 rounded-md px-2.5 py-1.5 text-left text-xs transition-colors ${
                                    isActive ? 'bg-raised' : 'hover:bg-raised/50'
                                }`}
                            >
                                <span className="flex min-w-0 items-center gap-2">
                                    <span
                                        className="h-2.5 w-2.5 shrink-0 rounded-full"
                                        style={{ backgroundColor: seg.color }}
                                        aria-hidden="true"
                                    />
                                    <span className="truncate font-medium text-ink">
                                        {seg.label}
                                    </span>
                                </span>
                                <span className="flex shrink-0 items-center gap-3 tabular-nums">
                                    <span className="text-secondary">{inr(seg.value)}</span>
                                    <strong className="w-11 text-right font-semibold text-ink">
                                        {pctVal}%
                                    </strong>
                                </span>
                            </button>
                        );
                    })}
                </div>
            </div>

            <div className="mt-auto grid gap-2 border-t border-rule bg-canvas/45 px-5 py-3.5 text-xs tabular-nums">
                <div className="flex items-center justify-between gap-2">
                    <span className="text-secondary">Remaining cost basis</span>
                    <strong className="font-medium text-ink">
                        {inr(portfolio.investedAmount)}
                    </strong>
                </div>
                <div className="flex items-center justify-between gap-2">
                    <span className="text-secondary">Unrealized P&amp;L</span>
                    <strong className={`font-medium ${tone(portfolio.unrealizedPnl)}`}>
                        {signedMoney(portfolio.unrealizedPnl)}
                    </strong>
                </div>
                <div className="flex items-center justify-between gap-2 border-t border-rule/80 pt-2">
                    <span className="font-medium text-ink">Total P&amp;L</span>
                    <strong className={`font-semibold ${tone(portfolio.totalPnl)}`}>
                        {signedMoney(portfolio.totalPnl)}
                    </strong>
                </div>
            </div>
        </section>
    );
}

function EmptyPortfolioState({ onNavigateMarket }) {
    return (
        <div className="flex flex-1 flex-col items-center justify-center px-6 py-11 text-center sm:py-14">
            <svg
                viewBox="0 0 160 72"
                className="mb-4 h-16 w-36"
                aria-hidden="true"
            >
                <rect
                    x="12"
                    y="12"
                    width="136"
                    height="48"
                    rx="10"
                    fill="none"
                    stroke="var(--line)"
                    strokeWidth="1.4"
                    strokeDasharray="4 4"
                />
                <circle cx="40" cy="36" r="12" fill="none" stroke="var(--accent)" strokeWidth="2" strokeDasharray="52 24" />
                <rect x="64" y="27" width="46" height="6" rx="3" fill="var(--accent)" fillOpacity="0.85" />
                <rect x="64" y="39" width="66" height="5" rx="2.5" fill="var(--line)" />
            </svg>
            <h3 className="text-base font-semibold tracking-tight text-ink">
                No simulated stocks owned yet
            </h3>
            <p className="mt-1.5 max-w-md text-xs leading-relaxed text-secondary sm:text-sm">
                Your virtual balance is ready. Buy a simulated stock in Market &amp; trade to track
                quantities, average purchase price, market value, and unrealized P&amp;L here.
            </p>
            <button
                type="button"
                onClick={onNavigateMarket}
                className="mt-5 inline-flex min-h-10 items-center justify-center gap-2 rounded-lg bg-action px-4 py-2 text-xs font-semibold text-action-ink transition-opacity hover:opacity-90 sm:text-sm"
            >
                Explore Market &amp; trade
                <ArrowUpRight size={16} aria-hidden="true" />
            </button>
        </div>
    );
}

export default function PortfolioView({ portfolio, onSelect, onNavigate }) {
    const holdings = portfolio.holdings ?? [];
    const totalPnlNum = Number(portfolio.totalPnl) || 0;
    const netWorthNum = Number(portfolio.netWorth) || 0;
    const cashNum = Number(portfolio.cashBalance) || 0;
    const cashShare = netWorthNum > 0 ? ((cashNum / netWorthNum) * 100).toFixed(1) : '100.0';

    return (
        <div className="flex min-w-0 flex-col gap-5">
            {/* Compact Header */}
            <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h1 className="text-xl font-semibold tracking-tight text-ink sm:text-2xl">
                        Portfolio
                    </h1>
                    <p className="mt-0.5 text-xs text-secondary sm:text-sm">
                        Paper account balance, capital allocation, and open simulated positions.
                    </p>
                </div>
                <button
                    type="button"
                    onClick={() => onNavigate('market')}
                    className="inline-flex min-h-9 items-center justify-center gap-1.5 rounded-lg bg-action px-3.5 py-2 text-xs font-semibold text-action-ink transition-opacity hover:opacity-90 sm:text-sm"
                >
                    <span>Trade stocks</span>
                    <ArrowUpRight size={15} aria-hidden="true" />
                </button>
            </div>

            {/* Hero Net Worth + Supporting Metrics */}
            <section
                aria-label="Portfolio summary"
                className="grid min-w-0 grid-cols-1 overflow-hidden rounded-xl border border-rule bg-panel lg:grid-cols-12"
            >
                <div className="flex flex-col justify-between border-b border-rule bg-raised/55 p-5 sm:p-6 lg:col-span-5 lg:border-b-0 lg:border-r">
                    <div className="flex items-center justify-between gap-2">
                        <span className="inline-flex items-center gap-2 text-xs font-medium uppercase tracking-wider text-secondary">
                            <Wallet size={14} className="text-action" aria-hidden="true" />
                            Net worth · INR
                        </span>
                        <span className="rounded border border-rule bg-canvas/80 px-2 py-0.5 font-mono text-[10px] uppercase tracking-wider text-secondary">
                            Paper account
                        </span>
                    </div>

                    <div className="mt-4">
                        <strong className="block text-3xl font-semibold tracking-tight tabular-nums text-ink sm:text-4xl">
                            {inr(portfolio.netWorth)}
                        </strong>
                        <span
                            className={`mt-2 inline-flex items-center gap-1 text-xs font-medium tabular-nums ${tone(
                                portfolio.totalPnl
                            )}`}
                        >
                            {totalPnlNum > 0 && <ArrowUpRight size={14} aria-hidden="true" />}
                            {totalPnlNum < 0 && <ArrowDownRight size={14} aria-hidden="true" />}
                            {signedMoney(portfolio.totalPnl)} total P&amp;L
                        </span>
                    </div>
                </div>

                <div className="grid grid-cols-1 divide-y divide-rule sm:grid-cols-3 sm:divide-x sm:divide-y-0 lg:col-span-7">
                    <div className="flex min-w-0 flex-col justify-between p-5">
                        <div className="flex items-center justify-between gap-2 text-xs text-secondary">
                            <span>Available cash</span>
                            <Banknote size={15} className="shrink-0 text-action" aria-hidden="true" />
                        </div>
                        <div className="mt-3">
                            <strong className="block truncate text-xl font-semibold tracking-tight tabular-nums text-ink">
                                {inr(portfolio.cashBalance)}
                            </strong>
                            <small className="mt-1 block text-xs text-secondary">
                                {cashShare}% of account · Buying power
                            </small>
                        </div>
                    </div>

                    <div className="flex min-w-0 flex-col justify-between p-5">
                        <div className="flex items-center justify-between gap-2 text-xs text-secondary">
                            <span>Holdings value</span>
                            <Briefcase size={15} className="shrink-0 text-action" aria-hidden="true" />
                        </div>
                        <div className="mt-3">
                            <strong className="block truncate text-xl font-semibold tracking-tight tabular-nums text-ink">
                                {inr(portfolio.holdingsValue)}
                            </strong>
                            <small className="mt-1 block text-xs text-secondary">
                                {holdings.length}{' '}
                                {holdings.length === 1 ? 'open position' : 'open positions'}
                            </small>
                        </div>
                    </div>

                    <div className="flex min-w-0 flex-col justify-between p-5">
                        <div className="flex items-center justify-between gap-2 text-xs text-secondary">
                            <span>Realized P&amp;L</span>
                            <TrendingUp size={15} className="shrink-0 text-action" aria-hidden="true" />
                        </div>
                        <div className="mt-3">
                            <strong
                                className={`block truncate text-xl font-semibold tracking-tight tabular-nums ${tone(
                                    portfolio.realizedPnl
                                )}`}
                            >
                                {signedMoney(portfolio.realizedPnl)}
                            </strong>
                            <small className="mt-1 block text-xs text-secondary">
                                Closed trade results
                            </small>
                        </div>
                    </div>
                </div>
            </section>

            {/* Open Positions + Allocation Donut */}
            <div className="grid w-full min-w-0 max-w-full grid-cols-1 items-stretch gap-5 min-[1080px]:grid-cols-[minmax(0,1.55fr)_minmax(340px,1fr)]">
                <section className="panel w-full min-w-0 max-w-full flex flex-col overflow-hidden rounded-xl border border-rule bg-panel">
                    <div className="flex flex-wrap items-center justify-between gap-2 border-b border-rule px-5 py-3.5">
                        <div className="flex items-center gap-2">
                            <h2 className="text-sm font-semibold tracking-tight text-ink">
                                Open positions
                            </h2>
                            <span className="rounded border border-rule bg-raised px-1.5 py-0.5 font-mono text-[10px] tabular-nums text-secondary">
                                {holdings.length}
                            </span>
                        </div>
                        <span className="font-mono text-[10px] uppercase tracking-wider text-secondary">
                            Simulated INR
                        </span>
                    </div>

                    {holdings.length ? (
                        <div className="w-full min-w-0 max-w-full flex-1">
                            <ScrollableTable label="Portfolio holdings">
                                <table className="w-full border-collapse text-sm tabular-nums">
                                    <thead>
                                        <tr>
                                            <th scope="col" className="pl-3.5 sm:pl-5">Instrument</th>
                                            <th scope="col" className="right">Qty</th>
                                            <th scope="col" className="right">Avg. buy price</th>
                                            <th scope="col" className="right">Market value</th>
                                            <th scope="col" className="right">Unrealized P&amp;L</th>
                                            <th scope="col" className="relative pr-3.5 text-right sm:pr-5">
                                                <span className="sr-only">Action</span>
                                            </th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {holdings.map((holding) => {
                                            const pnl = Number(holding.unrealizedPnl) || 0;
                                            return (
                                                <tr
                                                    key={holding.symbol}
                                                    className="transition-colors hover:bg-raised/55"
                                                >
                                                    <td className="pl-3.5 sm:pl-5">
                                                        <button
                                                            type="button"
                                                            onClick={() => onSelect(holding.symbol)}
                                                            className="flex min-w-0 items-center gap-2.5 text-left"
                                                        >
                                                            <span
                                                                className="grid h-8 w-8 shrink-0 place-items-center rounded-md bg-raised text-[11px] font-semibold text-action"
                                                                aria-hidden="true"
                                                            >
                                                                {holding.symbol.slice(0, 2)}
                                                            </span>
                                                            <span className="min-w-0">
                                                                <strong className="block text-sm font-semibold text-ink hover:text-action">
                                                                    {holding.symbol}
                                                                </strong>
                                                                <small className="block truncate text-xs text-secondary">
                                                                    {holding.companyName}
                                                                </small>
                                                            </span>
                                                        </button>
                                                    </td>
                                                    <td className="right number font-medium text-ink">
                                                        {Number(holding.quantity).toLocaleString('en-IN')}
                                                    </td>
                                                    <td className="right number text-secondary">
                                                        {inr(holding.averagePrice)}
                                                    </td>
                                                    <td className="right number font-semibold text-ink">
                                                        {inr(holding.marketValue)}
                                                    </td>
                                                    <td
                                                        className={`right number font-semibold ${tone(
                                                            holding.unrealizedPnl
                                                        )}`}
                                                    >
                                                        <span className="inline-flex items-center justify-end gap-0.5">
                                                            {pnl > 0 && (
                                                                <ArrowUpRight size={13} aria-hidden="true" />
                                                            )}
                                                            {pnl < 0 && (
                                                                <ArrowDownRight size={13} aria-hidden="true" />
                                                            )}
                                                            {signedMoney(holding.unrealizedPnl)}
                                                        </span>
                                                    </td>
                                                    <td className="pr-3.5 text-right sm:pr-5">
                                                        <button
                                                            type="button"
                                                            onClick={() => onSelect(holding.symbol)}
                                                            aria-label={`Trade ${holding.symbol}`}
                                                            className="inline-flex min-h-8 items-center gap-1 rounded-md border border-rule bg-canvas px-2.5 py-1 text-xs font-medium text-ink transition-colors hover:border-action/50 hover:bg-raised hover:text-action"
                                                        >
                                                            <span className="hidden sm:inline">Trade</span>
                                                            <ArrowUpRight size={13} aria-hidden="true" />
                                                        </button>
                                                    </td>
                                                </tr>
                                            );
                                        })}
                                    </tbody>
                                </table>
                            </ScrollableTable>

                            <div className="mt-auto flex flex-wrap items-center justify-between gap-3 border-t border-rule bg-canvas/45 px-5 py-3 text-xs tabular-nums">
                                <span className="text-secondary">
                                    Remaining cost basis:{' '}
                                    <strong className="font-semibold text-ink">
                                        {inr(portfolio.investedAmount)}
                                    </strong>
                                </span>
                                <span className="text-secondary">
                                    Unrealized P&amp;L:{' '}
                                    <strong
                                        className={`font-semibold ${tone(portfolio.unrealizedPnl)}`}
                                    >
                                        {signedMoney(portfolio.unrealizedPnl)}
                                    </strong>
                                </span>
                            </div>
                        </div>
                    ) : (
                        <EmptyPortfolioState onNavigateMarket={() => onNavigate('market')} />
                    )}
                </section>

                <AllocationDonut portfolio={portfolio} />
            </div>
        </div>
    );
}
