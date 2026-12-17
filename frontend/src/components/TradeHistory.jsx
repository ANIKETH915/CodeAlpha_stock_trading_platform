import {
    ArrowDownRight,
    ArrowUpRight,
    ChevronLeft,
    ChevronRight,
    History,
    RefreshCw,
} from 'lucide-react';
import ScrollableTable from './ScrollableTable.jsx';
import { dateTime, inr, signedMoney, tone } from '../utils/format.js';
import { Loading } from './Feedback.jsx';

export default function TradeHistory({
    history,
    stocks = [],
    onPage,
    onRefresh,
    busy,
}) {
    const companyBySymbol = new Map(
        stocks.map((stock) => [stock.symbol, stock.companyName])
    );

    const totalElements = history?.totalElements ?? 0;
    const totalPages = history?.totalPages ?? 0;
    const rawPage = history?.page ?? 0;
    const currentPage = totalPages ? Math.min(Math.max(rawPage + 1, 1), totalPages) : 0;

    return (
        <div className="flex min-w-0 flex-col gap-5">
            {/* Compact Header + Toolbar */}
            <div className="flex flex-wrap items-end justify-between gap-3">
                <div>
                    <h1 className="text-xl font-semibold tracking-tight text-ink sm:text-2xl">
                        Order History
                    </h1>
                    <p className="mt-0.5 text-xs text-secondary sm:text-sm">
                        Executed simulated buy and sell transactions, newest first.
                    </p>
                </div>

                <div className="flex flex-wrap items-center gap-2">
                    <span className="inline-flex min-h-9 items-center gap-1.5 rounded-lg border border-rule bg-panel px-3 py-1.5 font-mono text-xs tabular-nums text-secondary">
                        <strong className="font-semibold text-ink">
                            {totalElements.toLocaleString('en-IN')}
                        </strong>
                        <span>{totalElements === 1 ? 'order' : 'orders'}</span>
                    </span>

                    {onRefresh && (
                        <button
                            type="button"
                            disabled={busy}
                            onClick={onRefresh}
                            className="inline-flex min-h-9 items-center gap-1.5 rounded-lg border border-rule bg-panel px-3 py-1.5 text-xs font-medium text-ink transition-colors hover:bg-raised disabled:opacity-50"
                        >
                            <RefreshCw
                                size={14}
                                className={busy ? 'spin' : ''}
                                aria-hidden="true"
                            />
                            <span>Refresh</span>
                        </button>
                    )}
                </div>
            </div>

            {/* Transaction Table Panel */}
            <section className="panel min-w-0 overflow-hidden rounded-xl border border-rule bg-panel">
                <div className="flex flex-wrap items-center justify-between gap-2 border-b border-rule px-5 py-3.5">
                    <div className="flex items-center gap-2">
                        <History size={15} className="text-action" aria-hidden="true" />
                        <h2 className="text-sm font-semibold tracking-tight text-ink">
                            Executed orders
                        </h2>
                    </div>
                    <span className="font-mono text-[10px] uppercase tracking-wider text-secondary">
                        Simulated INR · Newest first
                    </span>
                </div>

                {!history ? (
                    busy ? (
                        <Loading label="Loading orders…" />
                    ) : (
                        <div className="px-5 py-8 text-center text-xs text-secondary">
                            Order history unavailable. Use Refresh to try again.
                        </div>
                    )
                ) : history.items.length || totalElements > 0 ? (
                    <>
                        {history.items.length ? (
                            <ScrollableTable label="Executed orders">
                                <table className="w-full border-collapse text-sm tabular-nums">
                                    <thead>
                                        <tr>
                                            <th scope="col" className="pl-4 sm:pl-5">Instrument</th>
                                            <th scope="col">Side</th>
                                            <th scope="col" className="right">Qty</th>
                                            <th scope="col" className="right">Execution price</th>
                                            <th scope="col" className="right">Total value</th>
                                            <th scope="col" className="right">Realized P&amp;L</th>
                                            <th scope="col" className="pr-4 sm:pr-5">Date &amp; time</th>
                                        </tr>
                                    </thead>
                                <tbody>
                                    {history.items.map((trade) => {
                                        const isBuy = trade.side === 'BUY';
                                        const companyName = companyBySymbol.get(trade.symbol);
                                        return (
                                            <tr
                                                key={trade.id}
                                                className="transition-colors hover:bg-raised/50"
                                            >
                                                <td className="pl-4 sm:pl-5">
                                                    <div className="flex items-center gap-2.5">
                                                        <span
                                                            className="grid h-8 w-8 shrink-0 place-items-center rounded-md bg-raised text-[11px] font-semibold text-action"
                                                            aria-hidden="true"
                                                        >
                                                            {trade.symbol.slice(0, 2)}
                                                        </span>
                                                        <span className="min-w-0">
                                                            <strong className="block text-sm font-semibold text-ink">
                                                                {trade.symbol}
                                                            </strong>
                                                            {companyName && (
                                                                <small className="block truncate text-xs text-secondary">
                                                                    {companyName}
                                                                </small>
                                                            )}
                                                        </span>
                                                    </div>
                                                </td>
                                                <td>
                                                    <span
                                                        className={`inline-flex items-center gap-1 rounded border px-2 py-0.5 font-mono text-[11px] font-semibold uppercase tracking-wider ${
                                                            isBuy
                                                                ? 'border-gain/35 bg-gain/12 text-gain'
                                                                : 'border-loss/35 bg-loss/12 text-loss'
                                                        }`}
                                                    >
                                                        {isBuy ? (
                                                            <ArrowUpRight size={12} aria-hidden="true" />
                                                        ) : (
                                                            <ArrowDownRight size={12} aria-hidden="true" />
                                                        )}
                                                        {trade.side}
                                                    </span>
                                                </td>
                                                <td className="right number font-medium text-ink">
                                                    {Number(trade.quantity).toLocaleString('en-IN')}
                                                </td>
                                                <td className="right number text-secondary">
                                                    {inr(trade.unitPrice)}
                                                </td>
                                                <td className="right number font-semibold text-ink">
                                                    {inr(trade.totalAmount)}
                                                </td>
                                                <td
                                                    className={`right number font-semibold ${
                                                        isBuy ? 'text-secondary' : tone(trade.realizedPnl)
                                                    }`}
                                                >
                                                    {trade.side === 'SELL'
                                                        ? signedMoney(trade.realizedPnl)
                                                        : '—'}
                                                </td>
                                                <td className="nowrap pr-4 text-xs text-secondary sm:pr-5">
                                                    {dateTime(trade.executedAt)}
                                                </td>
                                            </tr>
                                        );
                                    })}
                                    </tbody>
                                </table>
                            </ScrollableTable>
                        ) : (
                            <div className="px-5 py-8 text-center text-xs text-secondary">
                                No executed orders on this page. Use Previous to return to earlier records.
                            </div>
                        )}

                        <div className="flex flex-wrap items-center justify-between gap-3 border-t border-rule bg-canvas/45 px-5 py-3 text-xs tabular-nums">
                            <span className="text-secondary">
                                Showing page <strong className="text-ink">{currentPage}</strong> of{' '}
                                <strong className="text-ink">{totalPages}</strong> ·{' '}
                                {totalElements.toLocaleString('en-IN')} executed{' '}
                                {totalElements === 1 ? 'order' : 'orders'}
                            </span>
                            <div className="inline-flex items-center gap-2">
                                <button
                                    type="button"
                                    className="inline-flex min-h-9 items-center gap-1 rounded-lg border border-rule bg-panel px-3 py-1.5 text-xs font-medium text-ink transition-colors hover:bg-raised disabled:opacity-45"
                                    disabled={busy || rawPage <= 0}
                                    onClick={() => onPage(Math.max(0, rawPage - 1))}
                                >
                                    <ChevronLeft size={15} aria-hidden="true" />
                                    <span>Previous</span>
                                </button>
                                <button
                                    type="button"
                                    className="inline-flex min-h-9 items-center gap-1 rounded-lg border border-rule bg-panel px-3 py-1.5 text-xs font-medium text-ink transition-colors hover:bg-raised disabled:opacity-45"
                                    disabled={busy || rawPage + 1 >= totalPages}
                                    onClick={() => onPage(rawPage + 1)}
                                >
                                    <span>Next</span>
                                    <ChevronRight size={15} aria-hidden="true" />
                                </button>
                            </div>
                        </div>
                    </>
                ) : (
                    <div className="flex flex-col items-center justify-center px-6 py-12 text-center">
                        <span className="mb-3 grid h-11 w-11 place-items-center rounded-xl border border-rule bg-raised text-action">
                            <History size={20} aria-hidden="true" />
                        </span>
                        <strong className="text-sm font-semibold text-ink">
                            No executed orders yet
                        </strong>
                        <p className="mt-1 max-w-sm text-xs leading-relaxed text-secondary">
                            Your completed simulated buy and sell trades will appear here with
                            execution prices, totals, and realized P&amp;L.
                        </p>
                    </div>
                )}
            </section>
        </div>
    );
}
