package com.tableorder.order.controller;

import com.tableorder.order.domain.OrderStatus;
import com.tableorder.order.dto.*;
import com.tableorder.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/stores/{storeId}")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<OrderDto> createOrder(
            @PathVariable Long storeId, @Valid @RequestBody OrderCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(storeId, request));
    }

    @GetMapping("/tables/{tableId}/orders")
    public ResponseEntity<List<OrderDto>> getOrdersBySession(
            @PathVariable Long storeId, @PathVariable Long tableId,
            @RequestParam Long sessionId) {
        return ResponseEntity.ok(orderService.getOrdersBySession(storeId, tableId, sessionId));
    }

    @GetMapping("/tables/{tableId}/orders/all")
    public ResponseEntity<List<OrderDto>> getOrdersByTable(
            @PathVariable Long storeId, @PathVariable Long tableId) {
        return ResponseEntity.ok(orderService.getOrdersByTable(storeId, tableId));
    }

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable Long storeId, @PathVariable Long orderId,
            @Valid @RequestBody OrderStatusRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(storeId, orderId, OrderStatus.valueOf(request.getStatus())));
    }

    @DeleteMapping("/orders/{orderId}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable Long storeId, @PathVariable Long orderId) {
        orderService.deleteOrder(storeId, orderId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/orders/{orderId}/items/{itemId}/quantity")
    public ResponseEntity<OrderDto> updateOrderItemQuantity(
            @PathVariable Long storeId, @PathVariable Long orderId, @PathVariable Long itemId,
            @Valid @RequestBody QuantityUpdateRequest request,
            @RequestHeader(value = "X-Role", defaultValue = "") String role,
            @RequestHeader(value = "X-User-Id", defaultValue = "") String userId) {
        return ResponseEntity.ok(orderService.updateOrderItemQuantity(
                storeId, orderId, itemId, request.getQuantity(), role, userId));
    }

    @GetMapping("/tables/{tableId}/orders/history")
    public ResponseEntity<List<OrderHistoryDto>> getOrderHistory(
            @PathVariable Long storeId, @PathVariable Long tableId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return ResponseEntity.ok(orderService.getOrderHistory(storeId, tableId, dateFrom, dateTo));
    }
}
