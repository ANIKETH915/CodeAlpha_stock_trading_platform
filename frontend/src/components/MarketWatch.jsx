import { useMemo, useState } from 'react';
import { ArrowDownRight, ArrowUpRight, Search, X } from 'lucide-react';

import { dateTime, inr, pct, tone } from '../utils/format.js';
import { Empty } from './Feedback.jsx';

export default function MarketWatch({ stocks, selected, onSelect }) {
    const [query, setQuery] = useState('');
    const [sort, setSort] = useState('symbol');

    const filtered = useMemo(
        () =>
            stocks
                .filter((stock) =>
                    `${stock.symbol} ${stock.companyName}`
                        .toLowerCase()
                        .includes(query.toLowerCase().trim())
                )
                .sort((first, second) =>
                    sort === 'price'
                        ? Number(second.price) - Number(first.price)
                        : sort === 'change'
                          ? Number(second.lastChangePercent) - Number(first.lastChangePercent)
                          : first.symbol.localeCompare(second.symbol)
                ),
        [stocks, query, sort]
    );

    const activeStock = stocks.find((stock) => stock.symbol === selected) || stocks[0];

    return (
        <section
            className="panel flex min-w-0 flex-col overflow-hidden rounded-lg border border-rule bg-panel min-[1180px]:rounded-none min-[1180px]:border-0"
            aria-labelledby="market-watch-heading"
        >
            <div className="flex min-h-[58px] items-center justify-between gap-2 border-b border-rule px-3.5 py-2">
                <div className="min-w-0">
                    <h2 id="market-watch-heading" className="text-xs font-semibold uppercase tracking-wider text-ink">
                        Market watch
                    </h2>
                    <p className="mt-0.5 text-[11px] text-secondary">
                        Simulated INR quotes
                    </p>
                </div>
                <span className="shrink-0 rounded border border-rule bg-raised px-1.5 py-0.5 font-mono text-[10px] font-medium tabular-nums text-secondary">
                    {stocks.length}
                </span>
            </div>

            <div className="grid gap-1.5 border-b border-rule bg-canvas/35 p-2.5 min-[640px]:grid-cols-[minmax(0,1fr)_auto] min-[1180px]:grid-cols-1">
                <label className="search flex min-w-0 items-center gap-2 rounded-md border border-rule bg-canvas px-2.5 text-secondary transition-colors focus-within:border-action focus-within:ring-2 focus-within:ring-action/20">
                    <Search size={14} className="shrink-0" aria-hidden="true" />
                    <input
                        className="min-h-8 w-full min-w-0 bg-transparent py-1 text-xs text-ink placeholder:text-secondary focus:outline-none"
                        aria-label="Search stocks"
                        placeholder="Search stocks"
                        value={query}
                        onChange={(event) => setQuery(event.target.value)}
                    />
                    {query && (
                        <button
                            type="button"
                            className="shrink-0 rounded p-0.5 text-secondary hover:text-ink"
                            aria-label="Clear stock search"
                            onClick={() => setQuery('')}
                        >
                            <X size={13} aria-hidden="true" />
                        </button>
                    )}
                </label>

                <select
                    aria-label="Sort stocks"
                    value={sort}
                    onChange={(event) => setSort(event.target.value)}
                    className="min-h-8 w-full min-w-0 rounded-md border border-rule bg-canvas px-2.5 py-1 text-xs font-medium text-ink focus:border-action focus:outline-none min-[640px]:w-auto min-[1180px]:w-full"
                >
                    <option value="symbol">Sort: Symbol A–Z</option>
                    <option value="price">Sort: Price high–low</option>
                    <option value="change">Sort: Change high–low</option>
                </select>
            </div>

            {filtered.length ? (
                <div
                    role="region"
                    aria-label="Simulated instruments"
                    className="grid grid-cols-1 divide-y divide-rule min-[640px]:grid-cols-2 min-[640px]:divide-y-0 min-[900px]:grid-cols-3 min-[1180px]:grid-cols-1 min-[1180px]:divide-y"
                >
                    {filtered.map((stock) => {
                        const isSelected = selected === stock.symbol;
                        const change = Number(stock.lastChangePercent);
                        const isNegative = change < 0;
                        const changeTone = tone(stock.lastChangePercent);

                        return (
                            <button
                                key={stock.symbol}
                                type="button"
                                aria-pressed={isSelected}
                                onClick={() => onSelect(stock.symbol)}
                                className={`flex min-h-[54px] w-full min-w-0 items-center justify-between gap-2 border-l-2 px-3 py-2 text-left transition-colors min-[640px]:border-b min-[640px]:border-r min-[640px]:border-b-rule min-[640px]:border-r-rule min-[1180px]:border-b-0 min-[1180px]:border-r-0 ${
                                    isSelected
                                        ? 'border-l-action bg-raised/95'
                                        : 'border-l-transparent bg-panel hover:bg-raised/50'
                                }`}
                            >
                                <div className="flex min-w-0 items-center gap-2.5">
                                    <span
                                        className={`grid h-7 w-7 shrink-0 place-items-center rounded text-[10px] font-semibold tracking-tight ${
                                            isSelected
                                                ? 'bg-action/15 text-action ring-1 ring-action/35'
                                                : 'bg-raised text-secondary'
                                        }`}
                                        aria-hidden="true"
                                    >
                                        {stock.symbol.slice(0, 2)}
                                    </span>
                                    <span className="min-w-0">
                                        <strong className={`block truncate text-xs font-semibold ${isSelected ? 'text-action' : 'text-ink'}`}>
                                            {stock.symbol}
                                        </strong>
                                        <small className="block truncate text-[11px] text-secondary">
                                            {stock.companyName}
                                        </small>
                                    </span>
                                </div>

                                <div className="shrink-0 text-right tabular-nums">
                                    <strong className="block text-xs font-semibold text-ink">
                                        {inr(stock.price)}
                                    </strong>
                                    <span
                                        className={`mt-0.5 inline-flex items-center justify-end gap-0.5 text-[11px] font-medium ${changeTone}`}
                                    >
                                        {isNegative ? (
                                            <ArrowDownRight size={12} aria-hidden="true" />
                                        ) : change > 0 ? (
                                            <ArrowUpRight size={12} aria-hidden="true" />
                                        ) : null}
                                        <span>{pct(stock.lastChangePercent)}</span>
                                    </span>
                                </div>
                            </button>
                        );
                    })}
                </div>
            ) : (
                <div className="p-2">
                    <Empty
                        title="No matching stocks"
                        description="Try another company name or symbol."
                    />
                </div>
            )}

            <div className="border-t border-rule px-3.5 py-2 text-[11px] leading-relaxed text-secondary">
                {activeStock
                    ? `Updated ${dateTime(activeStock.updatedAt)}`
                    : 'Awaiting simulated quotes'}
            </div>
        </section>
    );
}
