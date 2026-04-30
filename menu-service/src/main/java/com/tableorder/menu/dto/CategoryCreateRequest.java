package com.tableorder.menu.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class CategoryCreateRequest {
    @NotBlank(message = "Category name is required")
    private String name;
    private Integer sortOrder;
}
