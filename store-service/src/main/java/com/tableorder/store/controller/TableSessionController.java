package com.tableorder.store.controller;

import com.tableorder.store.dto.SessionDto;
import com.tableorder.store.service.TableSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stores/{storeId}/tables/{tableId}/session")
@RequiredArgsConstructor
public class TableSessionController {

    private final TableSessionService tableSessionService;

    @GetMapping
    public ResponseEntity<SessionDto> getActiveSession(
            @PathVariable Long storeId,
            @PathVariable Long tableId) {
        SessionDto session = tableSessionService.getActiveSession(tableId);
        if (session == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(session);
    }

    @PostMapping("/complete")
    public ResponseEntity<SessionDto> completeSession(
            @PathVariable Long storeId,
            @PathVariable Long tableId) {
        return ResponseEntity.ok(tableSessionService.completeSession(storeId, tableId));
    }
}
