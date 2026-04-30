package com.tableorder.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tableorder.order.client.NotificationServiceClient;
import com.tableorder.order.client.StoreServiceClient;
import com.tableorder.order.domain.*;
import com.tableorder.order.dto.*;
import com.tableorder.order.exception.ForbiddenException;
import com.tableorder.order.exception.ResourceNotFoundException;
import com.tableorder.order.repository.OrderHistoryRepository;
import com.tableorder.order.repository.OrderItemRepository;
import com.tableorder.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final OrderSseService orderSseService;
    private final StoreServiceClient storeServiceClient;
    private final NotificationServiceClient notificationServiceClient;
    private final ObjectMapper objectMapper;

    @Transactional
    public OrderDto createOrder(Long storeId, OrderCreateRequest request) {
        Long sessionId = storeServiceClient.ensureSession(storeId, request.getTableId());

        String orderNumber = generateOrderNumber();

        Order order = Order.builder()
                .storeId(storeId)
                .tableId(request.getTableId())
                .sessionId(sessionId)
                .orderNumber(orderNumber)
                .totalAmount(0)
                .build();

        for (OrderItemRequest itemReq : request.getItems()) {
            OrderItem item = OrderItem.builder()
                    .menuId(itemReq.getMenuId())
                    .menuName(itemReq.getMenuName())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(itemReq.getUnitPrice())
                    .build();
            order.addItem(item);
        }

        order.recalculateTotalAmount();
        Order saved = orderRepository.save(order);

        log.info("Order created: storeId={}, tableId={}, orderNumber={}", storeId, request.getTableId(), orderNumber);

        OrderDto dto = toDto(saved);
        orderSseService.publishEvent(storeId, "new-order", dto);

        return dto;
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersBySession(Long storeId, Long tableId, Long sessionId) {
        return orderRepository.findByStoreIdAndTableIdAndSessionIdOrderByCreatedAtDesc(storeId, tableId, sessionId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByTable(Long storeId, Long tableId) {
        return orderRepository.findByStoreIdAndTableIdOrderByCreatedAtDesc(storeId, tableId)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public OrderDto updateOrderStatus(Long storeId, Long orderId, OrderStatus status) {
        Order order = findOrder(storeId, orderId);
        order.updateStatus(status);

        OrderDto dto = toDto(order);
        orderSseService.publishEvent(storeId, "order-status-changed", dto);
        log.info("Order status updated: orderId={}, status={}", orderId, status);
        return dto;
    }

    @Transactional
    public void deleteOrder(Long storeId, Long orderId) {
        Order order = findOrder(storeId, orderId);
        orderRepository.delete(order);

        orderSseService.publishEvent(storeId, "order-deleted",
                java.util.Map.of("orderId", orderId, "tableId", order.getTableId()));
        log.info("Order deleted: storeId={}, orderId={}", storeId, orderId);
    }

    @Transactional
    public OrderDto updateOrderItemQuantity(Long storeId, Long orderId, Long itemId,
                                             int newQuantity, String role, String changedBy) {
        Order order = findOrder(storeId, orderId);

        OrderItem item = order.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found"));

        int oldQuantity = item.getQuantity();

        if (newQuantity < oldQuantity && !"OWNER".equals(role)) {
            throw new ForbiddenException("Only OWNER can decrease order item quantity");
        }

        item.updateQuantity(newQuantity);
        order.recalculateTotalAmount();

        OrderDto dto = toDto(order);
        orderSseService.publishEvent(storeId, "order-updated", dto);

        if (newQuantity != oldQuantity) {
            try {
                notificationServiceClient.sendOrderChangeNotification(storeId, orderId, changedBy,
                        item.getMenuName(), oldQuantity, newQuantity);
            } catch (Exception e) {
                log.warn("Failed to send notification for order change: {}", e.getMessage());
            }
        }

        log.info("Order item quantity updated: orderId={}, itemId={}, {}→{}", orderId, itemId, oldQuantity, newQuantity);
        return dto;
    }

    @Transactional
    public void archiveSessionOrders(Long storeId, Long tableId, Long sessionId) {
        List<Order> orders = orderRepository.findBySessionId(sessionId);
        LocalDateTime completedAt = LocalDateTime.now();

        for (Order order : orders) {
            String itemsJson;
            try {
                itemsJson = objectMapper.writeValueAsString(
                        order.getItems().stream().map(i -> java.util.Map.of(
                                "menuName", i.getMenuName(),
                                "quantity", i.getQuantity(),
                                "unitPrice", i.getUnitPrice()
                        )).toList());
            } catch (JsonProcessingException e) {
                itemsJson = "[]";
            }

            OrderHistory history = OrderHistory.builder()
                    .storeId(storeId)
                    .tableId(tableId)
                    .sessionId(sessionId)
                    .orderNumber(order.getOrderNumber())
                    .totalAmount(order.getTotalAmount())
                    .itemsJson(itemsJson)
                    .orderedAt(order.getCreatedAt())
                    .completedAt(completedAt)
                    .build();
            orderHistoryRepository.save(history);
        }

        orderRepository.deleteAll(orders);
        orderSseService.publishEvent(storeId, "table-reset",
                java.util.Map.of("tableId", tableId, "sessionId", sessionId));
        log.info("Orders archived: storeId={}, tableId={}, sessionId={}, count={}", storeId, tableId, sessionId, orders.size());
    }

    @Transactional(readOnly = true)
    public List<OrderHistoryDto> getOrderHistory(Long storeId, Long tableId, LocalDate dateFrom, LocalDate dateTo) {
        List<OrderHistory> histories;
        if (dateFrom != null && dateTo != null) {
            histories = orderHistoryRepository.findByStoreIdAndTableIdAndCompletedAtBetweenOrderByCompletedAtDesc(
                    storeId, tableId, dateFrom.atStartOfDay(), dateTo.atTime(LocalTime.MAX));
        } else {
            histories = orderHistoryRepository.findByStoreIdAndTableIdOrderByCompletedAtDesc(storeId, tableId);
        }
        return histories.stream().map(this::toHistoryDto).toList();
    }

    private Order findOrder(Long storeId, Long orderId) {
        return orderRepository.findById(orderId)
                .filter(o -> o.getStoreId().equals(storeId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private OrderDto toDto(Order order) {
        return OrderDto.builder()
                .id(order.getId())
                .storeId(order.getStoreId())
                .tableId(order.getTableId())
                .sessionId(order.getSessionId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .items(order.getItems().stream().map(i -> OrderItemDto.builder()
                        .id(i.getId()).menuId(i.getMenuId()).menuName(i.getMenuName())
                        .quantity(i.getQuantity()).unitPrice(i.getUnitPrice()).subtotal(i.getSubtotal())
                        .build()).toList())
                .createdAt(order.getCreatedAt())
                .build();
    }

    private OrderHistoryDto toHistoryDto(OrderHistory h) {
        return OrderHistoryDto.builder()
                .id(h.getId()).orderNumber(h.getOrderNumber()).totalAmount(h.getTotalAmount())
                .itemsJson(h.getItemsJson()).orderedAt(h.getOrderedAt()).completedAt(h.getCompletedAt())
                .build();
    }
}
