package com.tableorder.store.service;

import com.tableorder.store.client.OrderServiceClient;
import com.tableorder.store.domain.SessionStatus;
import com.tableorder.store.domain.TableSession;
import com.tableorder.store.dto.SessionDto;
import com.tableorder.store.exception.ResourceNotFoundException;
import com.tableorder.store.exception.SessionOperationException;
import com.tableorder.store.repository.TableSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TableSessionService {

    private final TableSessionRepository tableSessionRepository;
    private final OrderServiceClient orderServiceClient;

    @Transactional(readOnly = true)
    public SessionDto getActiveSession(Long tableId) {
        return tableSessionRepository.findByTableIdAndStatus(tableId, SessionStatus.ACTIVE)
                .map(this::toDto)
                .orElse(null);
    }

    @Transactional
    public SessionDto startSession(Long storeId, Long tableId) {
        return tableSessionRepository.findByTableIdAndStatus(tableId, SessionStatus.ACTIVE)
                .map(this::toDto)
                .orElseGet(() -> {
                    TableSession session = TableSession.builder()
                            .storeId(storeId)
                            .tableId(tableId)
                            .build();
                    TableSession saved = tableSessionRepository.save(session);
                    log.info("New session started: storeId={}, tableId={}, sessionId={}",
                            storeId, tableId, saved.getId());
                    return toDto(saved);
                });
    }

    @Transactional
    public SessionDto completeSession(Long storeId, Long tableId) {
        TableSession session = tableSessionRepository
                .findByTableIdAndStatus(tableId, SessionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active session found for table"));

        session.complete();

        try {
            orderServiceClient.archiveSessionOrders(storeId, tableId, session.getId());
            log.info("Session completed: storeId={}, tableId={}, sessionId={}",
                    storeId, tableId, session.getId());
        } catch (Exception e) {
            log.error("Failed to archive orders, rolling back session: {}", e.getMessage());
            session.reactivate();
            throw new SessionOperationException("Failed to complete session: order archiving failed");
        }

        return toDto(session);
    }

    private SessionDto toDto(TableSession session) {
        return SessionDto.builder()
                .id(session.getId())
                .storeId(session.getStoreId())
                .tableId(session.getTableId())
                .sessionToken(session.getSessionToken())
                .status(session.getStatus().name())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .build();
    }
}
