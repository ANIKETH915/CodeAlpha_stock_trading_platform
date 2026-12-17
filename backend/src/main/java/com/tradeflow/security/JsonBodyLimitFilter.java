package com.tradeflow.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Buffer at most one small synchronous MVC command, including any trailing bytes. */
final class JsonBodyLimitFilter extends OncePerRequestFilter {
    private final int limit;

    JsonBodyLimitFilter(int limit) {
        if (limit < 1 || limit > 1_048_576) {
            throw new IllegalArgumentException("JSON body limit must be 1 to 1048576 bytes");
        }
        this.limit = limit;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String type = request.getContentType();
        if (type == null || !request.getServletPath().startsWith("/api/v1/")
                || "OPTIONS".equals(request.getMethod())) {
            return true;
        }
        String media = type.split(";", 2)[0].strip().toLowerCase(Locale.ROOT);
        return !media.equals("application/json") && !media.endsWith("+json");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        byte[] body = request.getContentLengthLong() > limit
                ? null : request.getInputStream().readNBytes(limit + 1);
        if (body == null || body.length > limit) {
            response.setStatus(413);
            response.setHeader("Cache-Control", "no-store");
            response.setContentType("application/json");
            response.getWriter().write("{\"message\":\"JSON request too large\"}");
            return;
        }

        chain.doFilter(new HttpServletRequestWrapper(request) {
            private final ServletInputStream stream = new BodyStream(body);

            @Override
            public ServletInputStream getInputStream() {
                return stream;
            }

            @Override
            public BufferedReader getReader() {
                return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            }
        }, response);
    }

    private static final class BodyStream extends ServletInputStream {
        private final ByteArrayInputStream input;

        BodyStream(byte[] bytes) {
            input = new ByteArrayInputStream(bytes);
        }

        @Override
        public int read() {
            return input.read();
        }

        @Override
        public int read(byte[] bytes, int offset, int length) {
            return input.read(bytes, offset, length);
        }

        @Override
        public boolean isFinished() {
            return input.available() == 0;
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setReadListener(ReadListener listener) {
            throw new IllegalStateException("JSON commands use blocking reads");
        }
    }
}
