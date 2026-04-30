package com.tableorder.store.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableDto {
    private Long id;
    private Long storeId;
    private Integer tableNumber;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
