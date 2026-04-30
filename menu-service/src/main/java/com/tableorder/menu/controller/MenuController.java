package com.tableorder.menu.controller;

import com.tableorder.menu.dto.*;
import com.tableorder.menu.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores/{storeId}/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping
    public ResponseEntity<List<MenuDto>> getMenus(
            @PathVariable Long storeId,
            @RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(menuService.getMenus(storeId, categoryId));
    }

    @GetMapping("/{menuId}")
    public ResponseEntity<MenuDto> getMenu(
            @PathVariable Long storeId, @PathVariable Long menuId) {
        return ResponseEntity.ok(menuService.getMenu(storeId, menuId));
    }

    @PostMapping
    public ResponseEntity<MenuDto> createMenu(
            @PathVariable Long storeId, @Valid @RequestBody MenuCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(menuService.createMenu(storeId, request));
    }

    @PutMapping("/{menuId}")
    public ResponseEntity<MenuDto> updateMenu(
            @PathVariable Long storeId, @PathVariable Long menuId,
            @Valid @RequestBody MenuUpdateRequest request) {
        return ResponseEntity.ok(menuService.updateMenu(storeId, menuId, request));
    }

    @DeleteMapping("/{menuId}")
    public ResponseEntity<Void> deleteMenu(
            @PathVariable Long storeId, @PathVariable Long menuId) {
        menuService.deleteMenu(storeId, menuId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/order")
    public ResponseEntity<Void> updateMenuOrder(
            @PathVariable Long storeId, @RequestBody List<MenuSortRequest> sortRequests) {
        menuService.updateMenuOrder(storeId, sortRequests);
        return ResponseEntity.ok().build();
    }
}
