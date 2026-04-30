package com.tableorder.order.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderHistoryDto {
    private Long id;
    private String orderNumber;
    private Integer totalAmount;
    private String itemsJson;
    private LocalDateTime orderedAt;
    private LocalDateTime completedAt;
}
