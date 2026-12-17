const money = new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2,
});
export const inr = value =>
    value == null || !Number.isFinite(Number(value)) ? '—' : money.format(Number(value));
export const signedMoney = value =>
    value == null || !Number.isFinite(Number(value))
        ? '—'
        : `${Number(value) > 0 ? '+' : ''}${inr(value)}`;
export const pct = value =>
    value == null || !Number.isFinite(Number(value))
        ? '—'
        : `${Number(value) > 0 ? '+' : ''}${Number(value).toFixed(2)}%`;
export const tone = value =>
    value == null ? '' : Number(value) > 0 ? 'positive' : Number(value) < 0 ? 'negative' : '';
export const dateTime = value =>
    value && !Number.isNaN(Date.parse(value))
        ? new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium', timeStyle: 'short' }).format(
              new Date(value)
          )
        : '—';
export function validateQuantity(value) {
    if (!/^\d+$/.test(String(value))) return false;
    const quantity = Number(value);
    return Number.isSafeInteger(quantity) && quantity >= 1 && quantity <= 1000000;
}

/** Parses a non-negative decimal INR value into exact integer paise (BigInt). */
export function parsePaise(value) {
    if (value == null) return null;
    const raw = typeof value === 'number'
        ? (Number.isFinite(value) ? value.toFixed(2) : '')
        : String(value).trim();
    const match = /^(\d+)(?:\.(\d{1,2})\d*)?$/.exec(raw);
    if (!match) return null;
    const whole = BigInt(match[1]);
    const frac = BigInt((match[2] ?? '').padEnd(2, '0'));
    return whole * 100n + frac;
}

/** Exact minor-unit estimate in INR number without IEEE-754 multiplication boundary drift. */
export function multiplyPaise(price, quantity) {
    const unit = parsePaise(price);
    if (unit === null || !validateQuantity(quantity)) return null;
    return unit * BigInt(quantity);
}

export function paiseToNumber(paise) {
    if (typeof paise !== 'bigint') return null;
    return Number(paise) / 100;
}
