package com.tableorder.auth.dto;

import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenValidationResponse {
    private boolean valid;
    private String userId;
    private Long storeId;
    private String role;
    private String type;
}
