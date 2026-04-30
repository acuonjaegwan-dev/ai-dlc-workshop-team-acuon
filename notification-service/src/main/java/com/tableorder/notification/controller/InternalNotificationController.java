package com.tableorder.notification.controller;

import com.tableorder.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/notifications")
@RequiredArgsConstructor
public class InternalNotificationController {

    private final NotificationService notificationService;

    @PostMapping("/order-change")
    public ResponseEntity<Void> sendOrderChangeEmail(@RequestBody Map<String, Object> request) {
        notificationService.sendOrderChangeNotification(
                ((Number) request.get("storeId")).longValue(),
                ((Number) request.get("orderId")).longValue(),
                (String) request.get("changedBy"),
                (String) request.get("menuName"),
                ((Number) request.get("oldQuantity")).intValue(),
                ((Number) request.get("newQuantity")).intValue()
        );
        return ResponseEntity.ok().build();
    }
}
