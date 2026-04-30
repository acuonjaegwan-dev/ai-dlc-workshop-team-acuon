package com.tableorder.store.controller;

import com.tableorder.store.dto.SessionDto;
import com.tableorder.store.service.TableSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/sessions")
@RequiredArgsConstructor
public class InternalSessionController {

    private final TableSessionService tableSessionService;

    @PostMapping("/start")
    public ResponseEntity<SessionDto> startSession(@RequestBody Map<String, Long> request) {
        Long storeId = request.get("storeId");
        Long tableId = request.get("tableId");
        return ResponseEntity.ok(tableSessionService.startSession(storeId, tableId));
    }
}
