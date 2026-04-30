package com.tableorder.menu.dto;

import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class CategoryDto {
    private Long id;
    private Long storeId;
    private String name;
    private Integer sortOrder;
}
