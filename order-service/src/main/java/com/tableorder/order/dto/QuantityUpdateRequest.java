package com.tableorder.order.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuantityUpdateRequest {
    @NotNull @Min(1) private Integer quantity;
}
