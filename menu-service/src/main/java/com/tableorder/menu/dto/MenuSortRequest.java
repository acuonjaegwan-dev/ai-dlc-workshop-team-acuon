package com.tableorder.menu.dto;

import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class MenuSortRequest {
    private Long menuId;
    private Integer sortOrder;
}
