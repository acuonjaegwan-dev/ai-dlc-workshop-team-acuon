package com.tableorder.store.controller;

import com.tableorder.store.dto.TableCreateRequest;
import com.tableorder.store.dto.TableDto;
import com.tableorder.store.service.TableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores/{storeId}/tables")
@RequiredArgsConstructor
public class TableController {

    private final TableService tableService;

    @GetMapping
    public ResponseEntity<List<TableDto>> getTables(@PathVariable Long storeId) {
        return ResponseEntity.ok(tableService.getTablesByStore(storeId));
    }

    @PostMapping
    public ResponseEntity<TableDto> createTable(
            @PathVariable Long storeId,
            @Valid @RequestBody TableCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tableService.createTable(storeId, request));
    }

    @GetMapping("/{tableId}")
    public ResponseEntity<TableDto> getTable(
            @PathVariable Long storeId,
            @PathVariable Long tableId) {
        return ResponseEntity.ok(tableService.getTable(storeId, tableId));
    }
}
