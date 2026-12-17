import { request } from './api.js';

export function getRisk(token, range, signal) {
    return request(`/research/risk?${new URLSearchParams({ range })}`, { token, signal });
}

export function runBacktest(token, options, signal) {
    return request(`/research/backtest?${new URLSearchParams(options)}`, { token, signal });
}
