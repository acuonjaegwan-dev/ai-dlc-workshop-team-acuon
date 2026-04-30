package com.tableorder.order.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItemRequest {
    @NotNull private Long menuId;
    @NotBlank private String menuName;
    @NotNull @Min(1) private Integer quantity;
    @NotNull @Min(0) private Integer unitPrice;
}
