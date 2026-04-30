package com.tableorder.menu.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class MenuUpdateRequest {
    @NotBlank private String name;
    @NotNull @Min(0) private Integer price;
    private String description;
    @NotNull private Long categoryId;
}
