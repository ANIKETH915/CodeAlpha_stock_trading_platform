import { matchesReceipt, validResponse } from './responses.js';

export class ApiError extends Error {
    constructor(message, status = 0) {
        super(message);
        this.name = 'ApiError';
        this.status = status;
    }
}

export function isUncertain(error) {
    return !error.status || error.status >= 500 || error.status === 408
        || (error.status >= 200 && error.status < 300);
}

function deadline(setting, fallback) {
    const ms = Number(setting);
    return Number.isInteger(ms) && ms > 0 && ms <= 120_000 ? ms : fallback;
}

const ordinary = deadline(import.meta.env?.VITE_API_TIMEOUT_MS, 10_000);
const research = deadline(import.meta.env?.VITE_RESEARCH_TIMEOUT_MS, 30_000);

export function resolveApiBase(configured = import.meta.env?.VITE_API_BASE_URL) {
    const trimmed = typeof configured === 'string' ? configured.trim().replace(/\/+$/, '') : '';
    if (!trimmed) return '/api/v1';
    try {
        const parsed = new URL(trimmed);
        const loopback = parsed.hostname === 'localhost' || parsed.hostname === '127.0.0.1';
        if (parsed.protocol === 'https:' || (parsed.protocol === 'http:' && loopback)) {
            const basePath = parsed.pathname === '/' ? '' : parsed.pathname;
            return `${parsed.origin}${basePath}/api/v1`;
        }
    } catch {
        // Fall through to reject invalid or insecure configured base URLs
    }
    return '/api/v1';
}

const API_BASE = resolveApiBase();

export async function request(path, {
    token, body, method = 'GET', signal, requestKey, intent, csv = false, csvMeta = false,
    timeout = path.startsWith('/research/') ? research : ordinary,
} = {}) {
    const headers = { Accept: csv || csvMeta ? 'text/csv' : 'application/json' };
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    if (token) headers.Authorization = `Bearer ${token}`;
    if (requestKey) headers['Idempotency-Key'] = requestKey;

    signal?.throwIfAborted();
    const controller = new AbortController();
    const cancel = () => controller.abort();
    signal?.addEventListener('abort', cancel, { once: true });
    const timer = setTimeout(() => controller.abort(
        new DOMException('Request timed out', 'TimeoutError')
    ), timeout);

    try {
        const response = await fetch(`${API_BASE}${path}`, {
            method,
            headers,
            body: body === undefined ? undefined : JSON.stringify(body),
            signal: controller.signal,
            cache: 'no-store',
            credentials: 'omit',
        });
        if ((csv || csvMeta) && response.ok) {
            if (!response.headers.get('content-type')?.includes('text/csv')) {
                throw new ApiError('Unexpected report format.', response.status);
            }
            const blob = await response.blob();
            if (csvMeta) {
                return {
                    blob,
                    truncated:
                        response.headers.get('X-TradeFlow-Truncated')?.toLowerCase() === 'true',
                };
            }
            return blob;
        }

        const data = await response.json().catch(() => null);
        controller.signal.throwIfAborted();
        if (!response.ok) {
            const fallback = response.status === 401
                ? 'Authentication required. Please sign in again.'
                : `Request failed (${response.status}).`;
            throw new ApiError(
                typeof data?.message === 'string' ? data.message : fallback,
                response.status
            );
        }
        if (!validResponse(path, method, data, body) || (intent && !matchesReceipt(data, intent))) {
            throw new ApiError('The server returned an unexpected response.', response.status);
        }
        return data;
    } catch (error) {
        if (controller.signal.reason?.name === 'TimeoutError') {
            throw new ApiError('Request timed out. Check your connection.', 408);
        }
        if (controller.signal.aborted) throw controller.signal.reason;
        if (error instanceof ApiError || error.name === 'AbortError') throw error;
        throw new ApiError('Could not reach TradeFlow. Check the backend connection.');
    } finally {
        clearTimeout(timer);
        signal?.removeEventListener('abort', cancel);
    }
}

export const api = {
    market: signal => request('/market/stocks', { signal }),
    status: signal => request('/status', { signal }),
    register: body => request('/auth/register', { method: 'POST', body }),
    login: body => request('/auth/login', { method: 'POST', body }),
    me: (token, signal) => request('/auth/me', { token, signal }),
    portfolio: (token, signal) => request('/portfolio', { token, signal }),
    history: (token, page = 0, signal) =>
        request(`/trades?page=${page}&size=20`, { token, signal }),
    receipt: (token, intent, signal) =>
        request(`/trades/receipts/${intent.key}`, { token, signal, intent }),
    trade: (token, side, body, requestKey, signal) => {
        if (!['buy', 'sell'].includes(side)) throw new Error('Invalid trade side');
        return request(`/trades/${side}`, {
            token, method: 'POST', body, requestKey, signal, intent: { ...body, side },
        });
    },
};
