package com.caldova.production.controller;

import com.caldova.production.repository.ProductionRepository;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class HealthControllerTest {
    private final ProductionRepository repository = mock(ProductionRepository.class);
    private final HealthController controller = new HealthController(repository);

    @Test
    void reportsUpWhenOracleConnectionCheckSucceeds() {
        ResponseEntity<Map<String, Object>> response = controller.health();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().get("status"));
        assertEquals(Map.of("oracle", "UP"), response.getBody().get("services"));
        verify(repository).checkConnection();
    }

    @Test
    void reportsDownWithServiceUnavailableWhenOracleConnectionCheckFails() {
        doThrow(new DataAccessResourceFailureException("db down")).when(repository).checkConnection();

        ResponseEntity<Map<String, Object>> response = controller.health();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("DOWN", response.getBody().get("status"));
        assertEquals(Map.of("oracle", "DOWN"), response.getBody().get("services"));
    }
}
