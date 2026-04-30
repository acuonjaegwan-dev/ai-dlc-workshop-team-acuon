package com.tableorder.menu.dto;

import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class MenuDto {
    private Long id;
    private Long storeId;
    private Long categoryId;
    private String name;
    private Integer price;
    private String description;
    private String imageUrl;
    private Integer sortOrder;
}
