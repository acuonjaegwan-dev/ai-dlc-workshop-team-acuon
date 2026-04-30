package com.tableorder.order.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderCreateRequest {
    @NotNull private Long tableId;
    @NotEmpty(message = "Order must have at least one item")
    private List<OrderItemRequest> items;
}
