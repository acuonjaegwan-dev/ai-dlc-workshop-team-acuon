package com.tableorder.auth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableLoginRequest {

    @NotNull(message = "Store ID is required")
    private Long storeId;

    @NotNull(message = "Table ID is required")
    private Long tableId;

    @NotNull(message = "Table number is required")
    private Integer tableNumber;

    @NotNull(message = "Password is required")
    private String password;
}
