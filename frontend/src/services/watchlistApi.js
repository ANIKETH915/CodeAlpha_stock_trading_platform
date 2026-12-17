import { request } from './api.js';

const ROOT = '/watchlist';

export const watchlistApi = {
    list: (token, signal) => request(ROOT, { token, signal }),

    add: (token, symbol) => request(`${ROOT}/items/${encodeURIComponent(symbol)}`, {
        token,
        method: 'POST',
    }),

    remove: (token, symbol) => request(`${ROOT}/items/${encodeURIComponent(symbol)}`, {
        token,
        method: 'DELETE',
    }),

    createAlert: (token, body) => request(`${ROOT}/alerts`, {
        token,
        method: 'POST',
        body,
    }),

    acknowledge: (token, id) => request(`${ROOT}/alerts/${encodeURIComponent(id)}/acknowledge`, {
        token,
        method: 'POST',
    }),

    removeAlert: (token, id) => request(`${ROOT}/alerts/${encodeURIComponent(id)}`, {
        token,
        method: 'DELETE',
    }),
};

export function unreadAlertCount(alerts) {
    return alerts.filter(alert => alert.triggeredAt && !alert.acknowledgedAt).length;
}

export function normalizeAlertTarget(raw) {
    const value = String(raw).trim();
    if (!/^(?:0|[1-9]\d{0,16})(?:\.\d{1,2})?$/.test(value) || !/[1-9]/.test(value)) {
        return null;
    }
    // Keep the decimal string intact rather than rounding via JavaScript Number.
    return value;
}
