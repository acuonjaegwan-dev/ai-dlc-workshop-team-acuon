package com.tableorder.order.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderDto {
    private Long id;
    private Long storeId;
    private Long tableId;
    private Long sessionId;
    private String orderNumber;
    private String status;
    private Integer totalAmount;
    private List<OrderItemDto> items;
    private LocalDateTime createdAt;
}
