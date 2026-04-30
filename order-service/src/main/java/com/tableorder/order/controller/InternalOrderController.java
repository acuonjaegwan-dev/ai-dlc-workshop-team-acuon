package com.tableorder.order.controller;

import com.tableorder.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/orders")
@RequiredArgsConstructor
public class InternalOrderController {

    private final OrderService orderService;

    @PostMapping("/archive")
    public ResponseEntity<Void> archiveSessionOrders(@RequestBody Map<String, Long> request) {
        orderService.archiveSessionOrders(
                request.get("storeId"), request.get("tableId"), request.get("sessionId"));
        return ResponseEntity.ok().build();
    }
}
