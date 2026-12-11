package com.tradeflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.tradeflow.repository.TraderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthControllerTest {
    private static final String PATH = "/api/v1/auth";
    private static final String PASSWORD = "example-test-only-password";
    @Autowired private TestRestTemplate http;
    @Autowired private TraderRepository traders;
    @Autowired private PasswordEncoder passwords;

    private String email() { return UUID.randomUUID() + "@example.test"; }

    private ResponseEntity<JsonNode> register(String email, String password) {
        return http.postForEntity(PATH + "/register", Map.of("displayName", "Test Trader",
                "email", email, "password", password), JsonNode.class);
    }

    private ResponseEntity<JsonNode> login(String email, String password) {
        return http.postForEntity(PATH + "/login", Map.of("email", email, "password", password), JsonNode.class);
    }

    private ResponseEntity<JsonNode> me(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return http.exchange(PATH + "/me", HttpMethod.GET, new HttpEntity<>(headers), JsonNode.class);
    }

    @Test void createsAccountAndHashesPassword() {
        String email = email();
        var result = register(email, PASSWORD);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        JsonNode body = result.getBody();
        assertNotNull(body);
        assertEquals(100000.0, body.path("cashBalance").asDouble());
        assertEquals("INR", body.path("currency").asText());
        assertFalse(body.has("passwordHash"));
        String hash = traders.findByEmail(email).orElseThrow().getPasswordHash();
        assertNotEquals(PASSWORD, hash);
        assertTrue(passwords.matches(PASSWORD, hash));
    }

    @Test void duplicateEmailIsRejectedCaseInsensitively() {
        String email = email();
        assertEquals(HttpStatus.CREATED, register(email, PASSWORD).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, register(email.toUpperCase(java.util.Locale.ROOT), PASSWORD).getStatusCode());
    }

    @Test void invalidRegistrationIsRejected() {
        assertEquals(HttpStatus.BAD_REQUEST, register("not-an-email", "short").getStatusCode());
    }

    @Test void rejectsPasswordOverBcryptByteLimit() {
        assertEquals(HttpStatus.BAD_REQUEST, register(email(), "é".repeat(37)).getStatusCode());
    }

    @Test void loginAndProfileUseAuthenticatedIdentity() {
        String email = email();
        var registered = register(email, PASSWORD);
        assertEquals(HttpStatus.CREATED, registered.getStatusCode());
        var login = login(email, PASSWORD);
        assertEquals(HttpStatus.OK, login.getStatusCode());
        JsonNode token = login.getBody();
        assertNotNull(token);
        assertEquals("Bearer", token.path("tokenType").asText());
        assertEquals(900, token.path("expiresIn").asInt());
        var profile = me(token.path("accessToken").asText());
        assertEquals(HttpStatus.OK, profile.getStatusCode());
        assertEquals(email, profile.getBody().path("email").asText());
        assertEquals(registered.getBody().path("id").asText(), profile.getBody().path("id").asText());
    }

    @Test void wrongPasswordAndUnknownUserAreRejected() {
        String email = email();
        assertEquals(HttpStatus.CREATED, register(email, PASSWORD).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, login(email, "wrong-password").getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, login(email(), PASSWORD).getStatusCode());
    }

    @Test void profileRequiresValidBearerToken() {
        assertEquals(HttpStatus.UNAUTHORIZED, http.getForEntity(PATH + "/me", String.class).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, me("invalid.token.value").getStatusCode());
    }
}
