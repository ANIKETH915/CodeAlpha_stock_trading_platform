package com.tradeflow.service;

import com.tradeflow.dto.AuthResponse;
import com.tradeflow.dto.LoginRequest;
import com.tradeflow.dto.RegisterRequest;
import com.tradeflow.dto.TraderResponse;
import com.tradeflow.entity.PaperAccount;
import com.tradeflow.entity.Trader;
import com.tradeflow.repository.PaperAccountRepository;
import com.tradeflow.repository.TraderRepository;
import com.tradeflow.security.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {
    private final TraderRepository traders;
    private final PaperAccountRepository accounts;
    private final PasswordEncoder passwords;
    private final TokenService tokens;
    private final String dummyHash;

    public AuthService(TraderRepository traders, PaperAccountRepository accounts,
                       PasswordEncoder passwords, TokenService tokens) {
        this.traders = traders;
        this.accounts = accounts;
        this.passwords = passwords;
        this.tokens = tokens;
        this.dummyHash = passwords.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public void register(RegisterRequest request) {
        validatePasswordBytes(request.password());
        String email = normalizeEmail(request.email());
        // Pay the same BCrypt cost even if another registration wins the unique email.
        String hash = passwords.encode(request.password());
        UUID id = UUID.randomUUID();
        if (traders.insertIfAbsent(id, request.displayName().strip(), email, hash) == 1) {
            accounts.saveAndFlush(new PaperAccount(id));
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw invalidCredentials();
        }
        Trader trader = traders.findByEmail(normalizeEmail(request.email())).orElse(null);
        String hash = trader == null ? dummyHash : trader.getPasswordHash();
        boolean matches = passwords.matches(request.password(), hash);
        if (!matches || trader == null) {
            throw invalidCredentials();
        }
        TraderResponse profile = response(trader, accountFor(trader.getId()));
        return new AuthResponse(tokens.issue(trader.getId()), "Bearer", TokenService.EXPIRY_SECONDS, profile);
    }

    @Transactional(readOnly = true)
    public TraderResponse me(UUID id) {
        Trader trader = traders.findById(id).orElseThrow(AuthService::invalidCredentials);
        return response(trader, accountFor(id));
    }

    private PaperAccount accountFor(UUID id) {
        return accounts.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Account unavailable"));
    }

    private static TraderResponse response(Trader trader, PaperAccount account) {
        return new TraderResponse(trader.getId(), trader.getDisplayName(), trader.getEmail(),
                account.getCashBalance(), "INR");
    }

    private static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static void validatePasswordBytes(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password exceeds 72 UTF-8 bytes");
        }
    }

    private static ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }
}
