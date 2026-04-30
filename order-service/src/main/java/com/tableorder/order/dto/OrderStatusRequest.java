package com.tableorder.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderStatusRequest {
    @NotBlank private String status;
}
