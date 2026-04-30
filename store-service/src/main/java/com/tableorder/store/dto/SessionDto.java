package com.tableorder.store.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionDto {
    private Long id;
    private Long storeId;
    private Long tableId;
    private String sessionToken;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
