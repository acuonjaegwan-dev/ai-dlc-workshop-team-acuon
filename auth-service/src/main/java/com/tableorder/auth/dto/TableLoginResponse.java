package com.tableorder.auth.dto;

import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableLoginResponse {
    private String token;
    private Long expiresIn;
    private Long tableId;
    private Integer tableNumber;
}
