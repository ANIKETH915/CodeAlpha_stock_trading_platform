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
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MarketControllerTest {
    @Autowired
    private TestRestTemplate restTemplate;

    private static final String PATH = "/api/v1/market/stocks";

    @Test
    void shouldListSeededStocksInSymbolOrder() {
        ResponseEntity<JsonNode> response = restTemplate.getForEntity(PATH, JsonNode.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        JsonNode body = response.getBody();
        assertNotNull(body);
        assertTrue(body.isArray());
        assertEquals(5, body.size());
        assertEquals("AAPL", body.get(0).path("symbol").asText());
        assertEquals("TSLA", body.get(4).path("symbol").asText());
    }

    @Test
    void shouldFindStockIgnoringCase() {
        ResponseEntity<JsonNode> response = restTemplate.getForEntity(PATH + "/aapl", JsonNode.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        JsonNode body = response.getBody();
        assertNotNull(body);
        assertEquals("AAPL", body.path("symbol").asText());
        assertEquals("Apple", body.path("companyName").asText());
    }

    @Test
    void shouldClearlyIdentifySimulatedPrices() {
        JsonNode body = restTemplate.getForObject(PATH + "/AAPL", JsonNode.class);
        assertNotNull(body);
        assertEquals(17850.00, body.path("price").asDouble(), 0.00001);
        assertEquals("INR", body.path("currency").asText());
        assertEquals("SIMULATED", body.path("marketDataMode").asText());
        assertTrue(body.path("updatedAt").isTextual());
    }

    @Test
    void shouldReturnNotFoundForUnknownSymbol() {
        assertEquals(HttpStatus.NOT_FOUND,
                restTemplate.getForEntity(PATH + "/UNKNOWN", JsonNode.class).getStatusCode());
    }
}
