package com.tableorder.store.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderServiceClient {

    private final RestTemplate restTemplate;

    @Value("${service.order.url}")
    private String orderServiceUrl;

    public void archiveSessionOrders(Long storeId, Long tableId, Long sessionId) {
        String url = orderServiceUrl + "/internal/orders/archive";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "storeId", storeId,
                "tableId", tableId,
                "sessionId", sessionId
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            restTemplate.postForEntity(url, request, Void.class);
            log.info("Order archiving successful: storeId={}, tableId={}, sessionId={}",
                    storeId, tableId, sessionId);
        } catch (Exception e) {
            log.error("Order archiving failed: {}", e.getMessage());
            throw new RuntimeException("Failed to archive orders", e);
        }
    }
}
