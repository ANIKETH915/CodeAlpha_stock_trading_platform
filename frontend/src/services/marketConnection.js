const STREAM_PATH = '/api/v1/market/stream';

export function marketSocketUrl({ development, configuredUrl, location }) {
    if (configuredUrl) {
        const url = new URL(configuredUrl);
        if (!['ws:', 'wss:'].includes(url.protocol) || url.username || url.password
            || url.search || url.hash || url.pathname !== STREAM_PATH) {
            throw new Error('Invalid market WebSocket URL.');
        }
        if (location.protocol === 'https:' && url.protocol !== 'wss:') {
            throw new Error('Secure pages require WSS.');
        }
        return url.href;
    }

    if (development && location.protocol === 'http:') {
        return `ws://127.0.0.1:8080${STREAM_PATH}`;
    }

    const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:';
    return `${protocol}//${location.host}${STREAM_PATH}`;
}

export function isMarketNotification(payload) {
    if (typeof payload !== 'string' || payload.length > 128) {
        return false;
    }
    try {
        const message = JSON.parse(payload);
        return message?.type === 'READY' || message?.type === 'MARKET_UPDATED';
    } catch {
        return false;
    }
}

/** Read-only socket. Reconnects with backoff and never sends a client command. */
export function createMarketConnection({
    openSocket,
    onUpdate,
    onStatus,
    schedule = setTimeout,
    cancel = clearTimeout,
}) {
    let socket;
    let retryTimer;
    let handshakeTimer;
    let stopped = false;
    let retries = 0;

    function clearHandshake() {
        if (handshakeTimer !== undefined) {
            cancel(handshakeTimer);
            handshakeTimer = undefined;
        }
    }

    function retry() {
        if (stopped || retryTimer !== undefined) {
            return;
        }
        onStatus('polling');
        const delay = Math.min(30000, 1000 * 2 ** Math.min(retries, 5));
        retries++;
        retryTimer = schedule(() => {
            retryTimer = undefined;
            connect();
        }, delay);
    }

    function disconnect(connection) {
        if (socket !== connection || stopped) {
            return;
        }
        socket = undefined;
        clearHandshake();
        try {
            connection.close();
        } catch {
            // The transport may already be closed.
        }
        retry();
    }

    function connect() {
        if (stopped) {
            return;
        }
        onStatus('connecting');
        let connection;
        try {
            connection = openSocket();
        } catch {
            retry();
            return;
        }
        socket = connection;

        handshakeTimer = schedule(() => disconnect(connection), 10000);
        connection.onmessage = (event) => {
            if (stopped || socket !== connection || !isMarketNotification(event.data)) {
                return;
            }
            clearHandshake();
            retries = 0;
            onStatus('connected');
            onUpdate();
        };
        connection.onerror = () => disconnect(connection);
        connection.onclose = () => disconnect(connection);
    }

    connect();
    return () => {
        stopped = true;
        clearHandshake();
        if (retryTimer !== undefined) {
            cancel(retryTimer);
        }
        const connection = socket;
        socket = undefined;
        if (connection) {
            connection.onmessage = null;
            connection.onclose = null;
            connection.onerror = null;
            try {
                connection.close();
            } catch {
                // Unmount is safe even if the transport failed.
            }
        }
    };
}
