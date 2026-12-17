import { useEffect, useState } from 'react';
import { ArrowDownLeft, ArrowUpRight, ShieldCheck } from 'lucide-react';

import {
    inr,
    multiplyPaise,
    paiseToNumber,
    parsePaise,
    pct,
    tone,
    validateQuantity,
} from '../utils/format.js';
import { Notice } from './Feedback.jsx';

const PRESET_QUANTITIES = ['1', '5', '10', '25'];

export default function OrderTicket({ stock, portfolio, busy, uncertain, onTrade }) {
    const [side, setSide] = useState('buy');
    const [quantity, setQuantity] = useState('1');
    const [reviewed, setReviewed] = useState(null);
    const [reviewNotice, setReviewNotice] = useState('');

    const holdingsReady = Array.isArray(portfolio?.holdings);
    const owned = holdingsReady
        ? (portfolio.holdings.find((holding) => holding.symbol === stock.symbol)?.quantity ?? 0)
        : 0;
    const valid = validateQuantity(quantity);
    const pricePaise = parsePaise(stock.price);
    const cashPaise = parsePaise(portfolio?.cashBalance);
    const estimatePaise = valid ? multiplyPaise(stock.price, quantity) : null;
    const estimate = estimatePaise !== null ? paiseToNumber(estimatePaise) : null;
    const isBuy = side === 'buy';
    const allowed =
        holdingsReady &&
        valid &&
        estimatePaise !== null &&
        (isBuy
            ? cashPaise !== null && estimatePaise <= cashPaise
            : Number(quantity) <= owned);

    const quoteChangedDuringReview =
        Boolean(reviewed) &&
        (reviewed.symbol !== stock.symbol ||
            reviewed.side !== side ||
            reviewed.quantity !== String(quantity) ||
            reviewed.pricePaise !== pricePaise ||
            !allowed);

    useEffect(() => {
        if (!holdingsReady || !reviewed || !quoteChangedDuringReview) return;
        const previousPrice = reviewed.priceFormatted;
        setReviewed(null);
        if (!allowed) {
            setReviewNotice('Quote or account eligibility changed — review order details again.');
        } else if (reviewed.pricePaise !== pricePaise) {
            setReviewNotice(
                `Simulated quote updated (${previousPrice} → ${inr(stock.price)}). Please review your order again.`
            );
        }
    }, [holdingsReady, reviewed, quoteChangedDuringReview, allowed, pricePaise, stock.price]);

    if (!holdingsReady) {
        return <Notice error>Account unavailable. Refresh to verify your holdings.</Notice>;
    }

    const confirm = Boolean(reviewed) && !quoteChangedDuringReview;

    function changeSide(next) {
        setSide(next);
        setReviewed(null);
        setReviewNotice('');
    }

    function updateQuantity(next) {
        setQuantity(next);
        setReviewed(null);
        setReviewNotice('');
    }

    function submit(event) {
        event.preventDefault();
        if (!allowed || busy || uncertain) return;
        setReviewNotice('');
        if (!confirm) {
            setReviewed({
                symbol: stock.symbol,
                side,
                quantity: String(quantity),
                pricePaise,
                priceFormatted: inr(stock.price),
            });
            return;
        }
        const started = onTrade(side, stock.symbol, Number(quantity));
        if (started !== false) {
            setReviewed(null);
        }
    }

    return (
        <form className="ticket grid gap-2 px-3.5 pb-3 pt-2" onSubmit={submit}>
            <div className="flex items-center justify-between gap-2 rounded-md border border-rule bg-canvas px-2.5 py-1.5">
                <div className="flex min-w-0 items-center gap-2.5">
                    <span
                        className="grid h-8 w-8 shrink-0 place-items-center rounded-md bg-raised text-xs font-semibold text-action"
                        aria-hidden="true"
                    >
                        {stock.symbol.slice(0, 2)}
                    </span>
                    <div className="min-w-0">
                        <strong className="block truncate text-sm font-semibold text-ink">
                            {stock.symbol}
                        </strong>
                        <small className="block truncate text-[11px] text-secondary">
                            {stock.companyName}
                        </small>
                    </div>
                </div>
                <div className="shrink-0 text-right tabular-nums">
                    <strong className="block text-sm font-semibold text-ink">
                        {inr(stock.price)}
                    </strong>
                    <small className={`block text-[11px] font-medium ${tone(stock.lastChangePercent)}`}>
                        {pct(stock.lastChangePercent)}
                    </small>
                </div>
            </div>

            <div>
                <div className="order-switch grid grid-cols-2 gap-1 rounded-md border border-rule bg-canvas p-1">
                    <button
                        type="button"
                        aria-pressed={isBuy}
                        className={isBuy ? 'active buy' : ''}
                        onClick={() => changeSide('buy')}
                        disabled={busy}
                    >
                        <ArrowDownLeft size={15} aria-hidden="true" /> Buy
                    </button>
                    <button
                        type="button"
                        aria-pressed={!isBuy}
                        className={!isBuy ? 'active sell' : ''}
                        onClick={() => changeSide('sell')}
                        disabled={busy}
                    >
                        <ArrowUpRight size={15} aria-hidden="true" /> Sell
                    </button>
                </div>
                <p className="mt-1 text-[11px] text-secondary">
                    {isBuy
                        ? 'Buy virtual shares using your available INR cash.'
                        : `Sell shares from your current ${stock.symbol} holding.`}
                </p>
            </div>

            <div className="grid gap-1.5">
                <div className="flex items-center justify-between gap-2">
                    <label
                        htmlFor={`qty-${stock.symbol}`}
                        className="text-xs font-semibold text-ink"
                    >
                        Quantity (shares)
                    </label>
                    <div className="flex items-center gap-1" aria-label="Quick quantity presets">
                        {PRESET_QUANTITIES.map((preset) => (
                            <button
                                key={preset}
                                type="button"
                                disabled={busy}
                                onClick={() => updateQuantity(preset)}
                                className={`rounded border px-2 py-0.5 text-[11px] font-medium tabular-nums transition-colors ${
                                    String(quantity) === preset
                                        ? 'border-action bg-raised text-action'
                                        : 'border-rule bg-canvas text-secondary hover:text-ink'
                                }`}
                            >
                                {preset}
                            </button>
                        ))}
                    </div>
                </div>

                <input
                    id={`qty-${stock.symbol}`}
                    className="min-h-9 w-full min-w-0 rounded-md border border-rule bg-canvas px-3 py-1.5 text-sm font-medium tabular-nums text-ink focus:border-action focus:outline-none focus:ring-2 focus:ring-action/20"
                    type="number"
                    min="1"
                    max="1000000"
                    step="1"
                    required
                    value={quantity}
                    onChange={(event) => updateQuantity(event.target.value)}
                    disabled={busy}
                />
                {!valid && (
                    <p className="text-[11px] text-[var(--bad)]" role="alert">
                        Enter a whole number of shares from 1 to 1,000,000.
                    </p>
                )}
            </div>

            <div className="ticket-lines grid gap-2 rounded-md border border-rule bg-canvas/60 px-3 py-2.5 text-xs">
                <div className="flex items-center justify-between gap-2">
                    <span className="text-secondary">
                        {isBuy ? 'Estimated cost' : 'Estimated proceeds'}
                    </span>
                    <strong className="text-sm font-semibold tabular-nums text-ink">
                        {inr(estimate)}
                    </strong>
                </div>
                <div className="flex items-center justify-between gap-2 border-t border-rule/70 pt-2">
                    <span className="text-secondary">Available cash</span>
                    <span className="font-medium tabular-nums text-ink">
                        {inr(portfolio.cashBalance)}
                    </span>
                </div>
                <div className="flex items-center justify-between gap-2">
                    <span className="text-secondary">Available shares</span>
                    <span className="font-medium tabular-nums text-ink">
                        {owned}
                    </span>
                </div>
            </div>

            {!allowed && valid && (
                <Notice error>
                    {isBuy
                        ? 'Estimated cost exceeds your available virtual cash.'
                        : owned === 0
                          ? `You do not own any ${stock.symbol} shares to sell.`
                          : `Quantity exceeds your ${owned} owned ${stock.symbol} ${
                                owned === 1 ? 'share' : 'shares'
                            }.`}
                </Notice>
            )}

            {reviewNotice && !confirm && <Notice>{reviewNotice}</Notice>}

            {confirm && (
                <Notice>
                    Step 2 of 2: Confirm {side} of {quantity} {stock.symbol}{' '}
                    {Number(quantity) === 1 ? 'share' : 'shares'} at {inr(stock.price)}.
                </Notice>
            )}

            <div className="grid gap-2">
                <button
                    type="submit"
                    className={`primary-button full inline-flex min-h-10 w-full items-center justify-center gap-2 rounded-md px-4 py-2.5 text-sm font-semibold ${
                        !isBuy ? 'sell-button' : ''
                    }`}
                    disabled={!allowed || busy || uncertain}
                >
                    {busy ? 'Submitting…' : confirm ? `Confirm ${side} order` : `Review ${side} order`}
                    {isBuy ? (
                        <ArrowDownLeft size={16} aria-hidden="true" />
                    ) : (
                        <ArrowUpRight size={16} aria-hidden="true" />
                    )}
                </button>
                {confirm && (
                    <button
                        type="button"
                        className="text-button justify-center py-1 text-xs font-medium text-action hover:underline"
                        onClick={() => setReviewed(null)}
                    >
                        Cancel review
                    </button>
                )}
            </div>

            <p className="ticket-foot flex items-start gap-2 text-[11px] leading-relaxed text-secondary">
                <ShieldCheck size={14} className="mt-0.5 shrink-0 text-action" aria-hidden="true" />
                <span>Virtual INR funds only · Server determines execution price.</span>
            </p>
        </form>
    );
}
