package com.tableorder.menu.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class MenuCreateRequest {
    @NotBlank(message = "Menu name is required")
    private String name;

    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price must be 0 or greater")
    private Integer price;

    private String description;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    private Integer sortOrder;
}
