package com.tableorder.order.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceClient {

    private final RestTemplate restTemplate;

    @Value("${service.notification.url}")
    private String notificationServiceUrl;

    public void sendOrderChangeNotification(Long storeId, Long orderId, String changedBy,
                                             String menuName, int oldQuantity, int newQuantity) {
        String url = notificationServiceUrl + "/internal/notifications/order-change";
        Map<String, Object> body = Map.of(
                "storeId", storeId,
                "orderId", orderId,
                "changedBy", changedBy,
                "menuName", menuName,
                "oldQuantity", oldQuantity,
                "newQuantity", newQuantity
        );

        try {
            restTemplate.postForEntity(url, body, Void.class);
            log.info("Order change notification sent: orderId={}", orderId);
        } catch (Exception e) {
            log.warn("Failed to send order change notification: {}", e.getMessage());
        }
    }
}
