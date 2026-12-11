package com.tradeflow;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class TradeFlowApplicationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldReturnApplicationStatus() {

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        "/api/v1/status",
                        JsonNode.class
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());

        JsonNode body = response.getBody();

        assertNotNull(body);
        assertEquals("TradeFlow", body.path("application").asText());
        assertEquals("UP", body.path("status").asText());
        assertEquals("PAPER_TRADING", body.path("mode").asText());
        assertEquals("v1", body.path("apiVersion").asText());
    }

    @Test
    void shouldReturnHealthyApplication() {

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        "/actuator/health",
                        JsonNode.class
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());

        JsonNode body = response.getBody();

        assertNotNull(body);
        assertEquals("UP", body.path("status").asText());
    }
}