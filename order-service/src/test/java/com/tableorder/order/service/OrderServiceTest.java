package com.tableorder.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tableorder.order.client.NotificationServiceClient;
import com.tableorder.order.client.StoreServiceClient;
import com.tableorder.order.domain.Order;
import com.tableorder.order.domain.OrderItem;
import com.tableorder.order.domain.OrderStatus;
import com.tableorder.order.dto.OrderCreateRequest;
import com.tableorder.order.dto.OrderDto;
import com.tableorder.order.dto.OrderItemRequest;
import com.tableorder.order.exception.ForbiddenException;
import com.tableorder.order.repository.OrderHistoryRepository;
import com.tableorder.order.repository.OrderItemRepository;
import com.tableorder.order.repository.OrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @InjectMocks
    private OrderService orderService;

    @Mock private OrderRepository orderRepository;
    @Mock private OrderItemRepository orderItemRepository;
    @Mock private OrderHistoryRepository orderHistoryRepository;
    @Mock private OrderSseService orderSseService;
    @Mock private StoreServiceClient storeServiceClient;
    @Mock private NotificationServiceClient notificationServiceClient;
    @Mock private ObjectMapper objectMapper;

    @Test
    @DisplayName("주문 생성 성공")
    void createOrder_success() {
        OrderCreateRequest request = OrderCreateRequest.builder()
                .tableId(1L)
                .items(List.of(OrderItemRequest.builder()
                        .menuId(1L).menuName("김치찌개").quantity(2).unitPrice(9000).build()))
                .build();

        given(storeServiceClient.ensureSession(1L, 1L)).willReturn(1L);
        given(orderRepository.save(any(Order.class))).willAnswer(inv -> {
            Order o = inv.getArgument(0);
            return o;
        });

        OrderDto result = orderService.createOrder(1L, request);

        assertThat(result.getTotalAmount()).isEqualTo(18000);
        then(orderSseService).should().publishEvent(eq(1L), eq("new-order"), any());
    }

    @Test
    @DisplayName("STAFF가 수량 하향 변경 시 ForbiddenException 발생")
    void updateOrderItemQuantity_staffDecreaseThrows() {
        OrderItem item = OrderItem.builder()
                .id(1L).menuId(1L).menuName("김치찌개").quantity(3).unitPrice(9000).build();

        List<OrderItem> items = new ArrayList<>();
        items.add(item);

        Order order = Order.builder()
                .id(1L).storeId(1L).tableId(1L).sessionId(1L)
                .orderNumber("ORD-TEST").status(OrderStatus.PENDING)
                .totalAmount(27000).items(items).build();
        item.setOrder(order);

        given(orderRepository.findById(1L)).willReturn(Optional.of(order));

        assertThatThrownBy(() ->
                orderService.updateOrderItemQuantity(1L, 1L, 1L, 2, "STAFF", "user1"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("OWNER");
    }

    @Test
    @DisplayName("OWNER가 수량 하향 변경 성공")
    void updateOrderItemQuantity_ownerDecreaseSuccess() {
        OrderItem item = OrderItem.builder()
                .id(1L).menuId(1L).menuName("김치찌개").quantity(3).unitPrice(9000).build();

        List<OrderItem> items = new ArrayList<>();
        items.add(item);

        Order order = Order.builder()
                .id(1L).storeId(1L).tableId(1L).sessionId(1L)
                .orderNumber("ORD-TEST").status(OrderStatus.PENDING)
                .totalAmount(27000).items(items).build();
        item.setOrder(order);

        given(orderRepository.findById(1L)).willReturn(Optional.of(order));

        OrderDto result = orderService.updateOrderItemQuantity(1L, 1L, 1L, 2, "OWNER", "owner1");

        assertThat(result.getTotalAmount()).isEqualTo(18000);
        then(notificationServiceClient).should().sendOrderChangeNotification(eq(1L), eq(1L), eq("owner1"), eq("김치찌개"), eq(3), eq(2));
    }
}
