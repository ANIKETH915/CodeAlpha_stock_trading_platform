import { ArrowDownRight, ArrowUpRight, Search, X } from 'lucide-react';
import { useMemo, useState } from 'react';
import ScrollableTable from './ScrollableTable.jsx';
import { inr, pct, tone } from '../utils/format.js';
import { Empty } from './Feedback.jsx';

export default function MarketTable({ stocks, onSelect, selected }) {
    const [query, setQuery] = useState('');
    const [sort, setSort] = useState('symbol');
    const filtered = useMemo(
        () =>
            stocks
                .filter((s) =>
                    `${s.symbol} ${s.companyName}`
                        .toLowerCase()
                        .includes(query.toLowerCase().trim())
                )
                .sort((a, b) =>
                    sort === 'price'
                        ? Number(b.price) - Number(a.price)
                        : sort === 'change'
                          ? Number(b.lastChangePercent) - Number(a.lastChangePercent)
                          : a.symbol.localeCompare(b.symbol)
                ),
        [stocks, query, sort]
    );

    return (
        <div className="min-w-0">
            <div className="mx-3.5 mb-3.5 flex flex-wrap items-center gap-2.5 sm:mx-5">
                <label className="flex min-h-9 min-w-[160px] flex-1 items-center gap-2 rounded-lg border border-rule bg-canvas px-3 text-secondary transition-colors focus-within:border-action focus-within:ring-2 focus-within:ring-action/20">
                    <Search size={15} className="shrink-0" aria-hidden="true" />
                    <input
                        className="w-full min-w-0 bg-transparent py-1.5 text-xs text-ink placeholder:text-secondary focus:outline-none sm:text-sm"
                        aria-label="Search stocks"
                        placeholder="Search by symbol or company"
                        value={query}
                        onChange={(e) => setQuery(e.target.value)}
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
                    onChange={(e) => setSort(e.target.value)}
                    className="min-h-9 rounded-lg border border-rule bg-canvas px-3 py-1.5 text-xs font-medium text-ink focus:border-action focus:outline-none sm:text-sm"
                >
                    <option value="symbol">Sort: Symbol A–Z</option>
                    <option value="price">Sort: Price high–low</option>
                    <option value="change">Sort: Change high–low</option>
                </select>
            </div>

            {filtered.length ? (
                <ScrollableTable label="Market quotes">
                    <table className="w-full border-collapse text-sm tabular-nums">
                        <thead>
                            <tr>
                                <th scope="col" className="pl-3.5 sm:pl-5">Instrument</th>
                                <th scope="col" className="right">Quote</th>
                                <th scope="col" className="right">Change</th>
                                <th scope="col" className="pr-3.5 text-right sm:pr-5">
                                    <span className="sr-only">Open order ticket</span>
                                </th>
                            </tr>
                        </thead>
                        <tbody>
                            {filtered.map((stock) => {
                                const isSelected = selected === stock.symbol;
                                const change = Number(stock.lastChangePercent);
                                return (
                                    <tr
                                        key={stock.symbol}
                                        className={`transition-colors hover:bg-raised/60 ${
                                            isSelected ? 'selected-row' : ''
                                        }`}
                                    >
                                        <td className="pl-3.5 sm:pl-5">
                                            <button
                                                type="button"
                                                onClick={() => onSelect(stock.symbol)}
                                                className="flex w-full min-w-0 max-w-full items-center gap-2.5 text-left sm:gap-3"
                                            >
                                                <span
                                                    className={`grid h-8 w-8 shrink-0 place-items-center rounded-md text-[11px] font-semibold ${
                                                        isSelected
                                                            ? 'bg-action/15 text-action ring-1 ring-action/30'
                                                            : 'bg-raised text-secondary'
                                                    }`}
                                                    aria-hidden="true"
                                                >
                                                    {stock.symbol.slice(0, 2)}
                                                </span>
                                                <span className="min-w-0">
                                                    <strong className="block text-sm font-semibold text-ink">
                                                        {stock.symbol}
                                                    </strong>
                                                    <small className="block truncate text-xs text-secondary">
                                                        {stock.companyName}
                                                    </small>
                                                </span>
                                            </button>
                                        </td>
                                        <td className="right number font-semibold text-ink">
                                            {inr(stock.price)}
                                        </td>
                                        <td className={`right number font-medium ${tone(stock.lastChangePercent)}`}>
                                            <span className="inline-flex items-center justify-end gap-0.5">
                                                {change < 0 ? (
                                                    <ArrowDownRight size={13} aria-hidden="true" />
                                                ) : change > 0 ? (
                                                    <ArrowUpRight size={13} aria-hidden="true" />
                                                ) : null}
                                                {pct(stock.lastChangePercent)}
                                            </span>
                                        </td>
                                        <td className="pr-3.5 text-right sm:pr-5">
                                            <button
                                                type="button"
                                                className="inline-flex min-h-8 items-center gap-1 rounded-md border border-rule bg-canvas px-2 py-1 text-xs font-medium text-ink transition-colors hover:border-action/50 hover:bg-raised hover:text-action sm:px-2.5"
                                                aria-label={`Trade ${stock.symbol}`}
                                                onClick={() => onSelect(stock.symbol)}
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
            ) : (
                <div className="px-4 pb-4">
                    <Empty
                        title="No matching stocks"
                        description="Try another company name or symbol."
                    />
                </div>
            )}
        </div>
    );
}
