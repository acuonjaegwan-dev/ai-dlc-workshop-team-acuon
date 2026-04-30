package com.tableorder.order.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class StoreServiceClient {

    private final RestTemplate restTemplate;

    @Value("${service.store.url}")
    private String storeServiceUrl;

    public Long ensureSession(Long storeId, Long tableId) {
        String url = storeServiceUrl + "/internal/sessions/start";
        Map<String, Long> body = Map.of("storeId", storeId, "tableId", tableId);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, body, Map.class);
            if (response.getBody() != null) {
                Object id = response.getBody().get("id");
                return id instanceof Number ? ((Number) id).longValue() : Long.parseLong(id.toString());
            }
        } catch (Exception e) {
            log.error("Failed to ensure session: {}", e.getMessage());
        }
        throw new RuntimeException("Failed to ensure session for table " + tableId);
    }
}
