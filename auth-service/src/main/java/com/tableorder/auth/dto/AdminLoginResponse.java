package com.tableorder.auth.dto;

import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminLoginResponse {
    private String token;
    private Long expiresIn;
    private String role;
    private String username;
    private Long storeId;
}
