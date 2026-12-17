import { ArrowUpRight, Briefcase } from 'lucide-react';

import { inr, signedMoney, tone } from '../utils/format.js';

export default function PositionPanel({ stock, portfolio, onNavigateConditional }) {
    if (!stock || !Array.isArray(portfolio?.holdings)) {
        return null;
    }

    const holding = portfolio.holdings.find((item) => item.symbol === stock.symbol);
    const pnl = holding ? Number(holding.unrealizedPnl) : 0;
    const pnlTrend = pnl > 0 ? 'Gain' : pnl < 0 ? 'Loss' : 'Even';

    return (
        <section
            className="panel min-w-0 overflow-hidden rounded-lg border border-rule bg-panel min-[1180px]:rounded-none min-[1180px]:border-0"
            aria-labelledby="position-panel-heading"
        >
            <div className="flex items-center justify-between gap-2 border-b border-rule px-3.5 py-2.5">
                <div className="flex min-w-0 items-center gap-2">
                    <Briefcase size={14} className="shrink-0 text-action" aria-hidden="true" />
                    <h2 id="position-panel-heading" className="truncate text-xs font-semibold uppercase tracking-wider text-ink">
                        Your {stock.symbol} position
                    </h2>
                </div>
                {holding && (
                    <span className="shrink-0 rounded border border-rule bg-raised px-2 py-0.5 text-[11px] font-medium text-secondary">
                        Open
                    </span>
                )}
            </div>

            {holding ? (
                <div className="grid grid-cols-2 gap-px bg-rule text-xs">
                    <div className="bg-panel px-3.5 py-2">
                        <span className="block text-[11px] text-secondary">Shares owned</span>
                        <strong className="mt-0.5 block text-sm font-semibold tabular-nums text-ink">
                            {holding.quantity}
                        </strong>
                    </div>
                    <div className="bg-panel px-3.5 py-2">
                        <span className="block text-[11px] text-secondary">Avg. buy price</span>
                        <strong className="mt-0.5 block text-sm font-semibold tabular-nums text-ink">
                            {inr(holding.averagePrice)}
                        </strong>
                    </div>
                    <div className="bg-panel px-3.5 py-2">
                        <span className="block text-[11px] text-secondary">Holding value</span>
                        <strong className="mt-0.5 block text-sm font-semibold tabular-nums text-ink">
                            {inr(holding.marketValue)}
                        </strong>
                    </div>
                    <div className="bg-panel px-3.5 py-2">
                        <span className="block text-[11px] text-secondary">
                            Unrealized P&amp;L ({pnlTrend})
                        </span>
                        <strong className={`mt-0.5 block text-sm font-semibold tabular-nums ${tone(holding.unrealizedPnl)}`}>
                            {signedMoney(holding.unrealizedPnl)}
                        </strong>
                    </div>
                </div>
            ) : (
                <div className="px-3.5 py-2.5 text-xs leading-relaxed text-secondary">
                    <strong className="block font-medium text-ink">
                        No open position in {stock.symbol}
                    </strong>
                    <p className="mt-1">
                        Place a buy order to track shares owned, average cost, and unrealized P&amp;L here.
                    </p>
                </div>
            )}

            <div className="border-t border-rule px-3.5 py-2">
                <button
                    type="button"
                    className="inline-flex items-center gap-1.5 text-xs font-medium text-action hover:underline"
                    onClick={onNavigateConditional}
                >
                    Limit &amp; stop-loss orders <ArrowUpRight size={14} aria-hidden="true" />
                </button>
            </div>
        </section>
    );
}
