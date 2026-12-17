package com.tradeflow.market;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.PingMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Public, read-only invalidation channel. Prices remain authoritative in the REST API. */
@Component
public class MarketStreamHandler extends TextWebSocketHandler {

    static final int MAX_SESSIONS = 64;
    static final int MAX_SESSIONS_PER_IP = 8;
    private static final long HEARTBEAT_SECONDS = 45L;
    private static final TextMessage READY = new TextMessage("{\"type\":\"READY\"}");
    private static final TextMessage UPDATED = new TextMessage("{\"type\":\"MARKET_UPDATED\"}");

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, String> sessionIps = new ConcurrentHashMap<>();
    private final Map<String, Integer> ipCounts = new ConcurrentHashMap<>();
    private final ThreadPoolExecutor delivery = new ThreadPoolExecutor(
            2, 2, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(128),
            task -> {
                Thread thread = new Thread(task, "tradeflow-market-stream");
                thread.setDaemon(true);
                return thread;
            },
            new ThreadPoolExecutor.DiscardPolicy()
    );
    private final ScheduledExecutorService heartbeat = Executors.newSingleThreadScheduledExecutor(
            task -> {
                Thread thread = new Thread(task, "tradeflow-market-heartbeat");
                thread.setDaemon(true);
                return thread;
            }
    );

    public MarketStreamHandler() {
        heartbeat.scheduleWithFixedDelay(
                this::pruneAndPing, HEARTBEAT_SECONDS, HEARTBEAT_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        session.setTextMessageSizeLimit(256);
        session.setBinaryMessageSizeLimit(256);

        WebSocketSession safe = new ConcurrentWebSocketSessionDecorator(session, 3000, 4096);
        String peerIp = resolvePeerIp(session);
        boolean accepted = false;
        synchronized (sessions) {
            pruneClosedSessionsLocked();
            int currentForIp = ipCounts.getOrDefault(peerIp, 0);
            if (sessions.size() < MAX_SESSIONS && currentForIp < MAX_SESSIONS_PER_IP) {
                sessions.put(session.getId(), safe);
                sessionIps.put(session.getId(), peerIp);
                ipCounts.put(peerIp, currentForIp + 1);
                accepted = true;
            }
        }

        if (!accepted) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        send(safe, READY);
    }

    /** Called only after the simulation transaction has returned successfully. */
    public void publishUpdate() {
        for (WebSocketSession session : sessions.values()) {
            // Bounded, asynchronous delivery cannot block the simulation scheduler.
            // Missed invalidations are recovered by the client's periodic REST refresh.
            delivery.execute(() -> send(session, UPDATED));
        }
    }

    private void pruneAndPing() {
        synchronized (sessions) {
            pruneClosedSessionsLocked();
        }
        ByteBuffer payload = ByteBuffer.wrap(new byte[]{1});
        for (WebSocketSession session : sessions.values()) {
            if (!session.isOpen()) {
                removeSession(session.getId());
                continue;
            }
            try {
                session.sendMessage(new PingMessage(payload.duplicate()));
            } catch (IOException | RuntimeException failure) {
                disconnect(session, CloseStatus.GOING_AWAY);
            }
        }
    }

    private void pruneClosedSessionsLocked() {
        for (Map.Entry<String, WebSocketSession> entry : sessions.entrySet()) {
            if (!entry.getValue().isOpen()) {
                removeSessionLocked(entry.getKey());
            }
        }
    }

    private void send(WebSocketSession session, TextMessage message) {
        try {
            if (session.isOpen()) {
                session.sendMessage(message);
            } else {
                removeSession(session.getId());
            }
        } catch (IOException | RuntimeException failure) {
            disconnect(session, CloseStatus.SERVER_ERROR);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // This endpoint has no commands, subscriptions, authentication or order placement.
        disconnect(session, CloseStatus.POLICY_VIOLATION);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        removeSession(session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        disconnect(session, CloseStatus.SERVER_ERROR);
    }

    private void disconnect(WebSocketSession session, CloseStatus status) {
        removeSession(session.getId());
        try {
            if (session.isOpen()) {
                session.close(status);
            }
        } catch (IOException | RuntimeException ignored) {
            // Already disconnected or no longer writable.
        }
    }

    private void removeSession(String sessionId) {
        synchronized (sessions) {
            removeSessionLocked(sessionId);
        }
    }

    private void removeSessionLocked(String sessionId) {
        sessions.remove(sessionId);
        String peerIp = sessionIps.remove(sessionId);
        if (peerIp != null) {
            ipCounts.computeIfPresent(peerIp, (key, count) -> count <= 1 ? null : count - 1);
        }
    }

    private static String resolvePeerIp(WebSocketSession session) {
        InetSocketAddress remote = session.getRemoteAddress();
        if (remote == null || remote.getAddress() == null) {
            return "unknown";
        }
        return remote.getAddress().getHostAddress();
    }

    int activeSessionCount() {
        synchronized (sessions) {
            pruneClosedSessionsLocked();
            return sessions.size();
        }
    }

    @PreDestroy
    public void shutdown() {
        heartbeat.shutdownNow();
        delivery.shutdownNow();
        for (WebSocketSession session : sessions.values()) {
            disconnect(session, CloseStatus.GOING_AWAY);
        }
    }
}
